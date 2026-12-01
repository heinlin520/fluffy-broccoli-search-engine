package models;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.stream.Stream;


//Saves each document as a read-only file on disk and keeps them in memory
//index.tsv maps each id to its title
//Read/write lock keeps it safe when many threads use it at once.
public class FileDocumentStore implements DocumentStore{
    private static final String TMP = ".tmp";


    //Sort by title ignoring case; ties use the exact title so order is stable
    private static final Comparator<Document> ORDER = Comparator.comparing(
        Document::getTitle, String.CASE_INSENSITIVE_ORDER).thenComparing(Document::getTitle);

    //Document has no id, so we keep the file id next to it.
    private record Entry(String id, Document doc)
    {
    }
        private final Path docsDir;
        private final Path indexFile;
        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        private final Map<String, Entry> byTitle = new HashMap<>();
        private final List<StoreListener> listeners = new CopyOnWriteArrayList<>();

        public FileDocumentStore(Path dataDir) throws IOException
        {
            this.docsDir = dataDir.resolve("docs");
            this.indexFile = dataDir.resolve("index.tsv");
            Files.createDirectories(docsDir);
            cleanTempFiles();
            load();
        }

        //Deletes .tmp files left by a crash.
        private void cleanTempFiles() throws IOException
        {
            try (Stream<Path> s = Files.list(docsDir))
            {
                for(Path p : (Iterable<Path>) s::iterator)
                {
                    if(p.getFileName().toString().endsWith(TMP))
                        Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tmpOf(indexFile));
        }

        //Loads every document listed in index.
        private void  load() throws IOException
        {
            Set<String> knownIds = new HashSet<>();
            boolean repaired = false;
            if (Files.exists(indexFile))
            {
                for(String line : Files.readAllLines(indexFile, StandardCharsets.ISO_8859_1))
                {
                    int tab = line.indexOf('\t');
                    if (tab <= 0) continue;
                    String id = line.substring(0, tab);
                    String title = line.substring(tab + 1);
                    Path file = fileOf(id);
                    if(!Files.exists(file))
                    {
                        repaired = true;
                        continue;
                    }
                    String text = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
                    Document doc = new Document(title, text);
                    Entry dup = byTitle.put(doc.getTitle(), new Entry(id, doc));
                    if(dup != null)
                    {
                        repaired = true;
                        knownIds.remove(dup.id());
                    }
                    knownIds.add(id);
                }
            }

            //delete files that aren't in the index.
            try(Stream<Path> s = Files.list(docsDir))
            {
                for (Path p : (Iterable<Path>) s::iterator)
                {
                    String name = p.getFileName().toString();
                    if(name.endsWith(".txt") && !knownIds.contains(name.substring(0, name.length() - 4)))
                    {
                        deleteQuietly(p);
                    }
                }
            }
            if(repaired) writeIndexLocked();
        }

        //Return read only copy sorted by title.
        @Override
        public List<Document>  getAll()
        {
            lock.readLock().lock();
            try {
                List<Document> list = new ArrayList<>();
                for(Entry e : byTitle.values())
                    list.add(e.doc());
                list.sort(ORDER);
                return List.copyOf(list);
            }finally{
                lock.readLock().unlock();
            }
        }

        //Saves document. A document with the same title is replaced.
        @Override
        public Optional<Document> findByTitle(String title)
        {
            lock.readLock().lock();
            try{
                Entry e = byTitle.get(title == null ? "" : title.trim());
                return e == null ? Optional.empty() : Optional.of(e.doc());
            }finally{
                lock.readLock().unlock();
            }
        }

        @Override
        public Document put(String title, String text) throws IOException
        {
            Objects.requireNonNull(text, "text");
            String key = validateTitle(title);
            String id = UUID.randomUUID().toString();
            Document doc = new Document(key, text);

            Path file = fileOf(id);
            Path tmp = tmpOf(file);
            try{
                Files.write(tmp, text.getBytes(StandardCharsets.ISO_8859_1));
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE);
                file.toFile().setReadOnly();
            }catch(IOException | RuntimeException e)
            {
                deleteQuietly(tmp);
                deleteQuietly(file);
                throw e;
            }
            Entry old;
            lock.writeLock().lock();
            try{
                old = byTitle.put(key, new Entry(id, doc));
                try{
                    writeIndexLocked();
                } catch(IOException | RuntimeException e)
                {
                    if(old == null) byTitle.remove(key);
                    else byTitle.put(key, old);
                    deleteQuietly(file);
                    throw e;
                }
            }finally{
                lock.writeLock().unlock();
            }

            if(old != null)
                deleteQuietly(fileOf(old.id()));
            fire();
            return doc;
        }

        //Deletes documents by title. Unknown titles are ignored.
        @Override
        public void delete(Collection<String> titles) throws IOException
        {
            List<Entry> removed = new ArrayList<>();
            lock.writeLock().lock();
            try{
                Map<String, Entry> backup = new HashMap<>(byTitle);

                for(String t : titles)
                {
                    Entry e = byTitle.remove(t == null ? "" : t.trim());

                    if( e != null) removed.add(e);
                }
                if(removed.isEmpty()) return;
                try{
                    writeIndexLocked();
                } catch(IOException | RuntimeException e)
                {
                    byTitle.clear();
                    byTitle.putAll(backup);
                    throw e;
                }
            }finally{
                lock.writeLock().unlock();
            }
            for(Entry e : removed)
                deleteQuietly(fileOf(e.id()));
            fire();
        }

        @Override
        public void addListener(StoreListener l)
        {
            listeners.add(Objects.requireNonNull(l));
        }

        @Override
        public void removeListener(StoreListener l)
        {
            listeners.remove(l);
        }

        // Runs on a background thread, so GUI listeners have to use invokeLater.
        //Listener that throws is ignored.
        private void fire()
        {
            for(StoreListener l : listeners)
            {
                try{
                    l.storeChanged();
                } catch(RuntimeException ignored){

                }
            }
        }
        //Rewrites index.tsv. The caller must hold the write lock.
    private void writeIndexLocked() throws IOException
        {
            List<Entry> entries = new ArrayList<>(byTitle.values());
            entries.sort(Comparator.comparing(Entry::doc, ORDER));
            StringBuilder sb = new StringBuilder();
            for (Entry e : entries)
                sb.append(e.id()).append('\t').append(e.doc().getTitle()).append('\n');
            Path tmp = tmpOf(indexFile);
            Files.write(tmp, sb.toString().getBytes(StandardCharsets.ISO_8859_1));
            Files.move(tmp, indexFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }

        //Trims title. Tabs and line breaks would break index.tswv, so they're rejected
        private static String validateTitle(String title) {
            if (title == null) throw new IllegalArgumentException("title can't be null");

            String t = title.trim();

            if (t.isEmpty()) throw new IllegalArgumentException("title can't be blank");

            for (int i = 0; i < t.length(); i++) {
                char c = t.charAt(i);
                if (c == '\t' || c == '\n' || c == '\r') {
                    throw new IllegalArgumentException("title can't contain tabs or line breaks");
                }
            }
            return t;
        }

        private Path fileOf(String id)
        {
            return docsDir.resolve(id + ".txt");
        }

        //abc.txt -> abc.txt.tmp
        private static Path tmpOf(Path p)
        {
            return p.resolveSibling(p.getFileName() + TMP);
        }

        //Ignores errors; a leftover file is cleaned up at the next startup
        private static void deleteQuietly(Path p)
        {
            try{
                p.toFile().setWritable(true);

                Files.deleteIfExists(p);
            } catch(IOException ignored){

            }
        }
}
