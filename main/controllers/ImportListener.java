package controllers;

import models.Document;

//Messages ImportService sends back while an import runs.
//They're all called on a background thread, so GUI must use
//SwingUtitilies.invokeLater before touching the screen.
//One of onDone/onCancelled/onFailed is called, and is always called last.
public interface ImportListener
{
    //percent goes from 0 to 100 and never goes down.
    // 100 is only sent after the document is saved in the store.
    void onProgress(int percent);

    //import finished and the document is in the store.
    void onDone(Document document);

    //the user cancelled, nothing was saved.
    void onCancelled();

    //something failed(example: file couldn't be read), nothing was saved
    void onFailed(Exception error);
}