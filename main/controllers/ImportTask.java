package controllers;

//A handle for one running import. ImportService.start() gives one.
//It is also a FileImporter.Job, so P4's import UI can cancel it.
public interface ImportTask extends FileImporter.Job
{
    //Asks the import to stop. returns right away; the worker thread notices
    //later and calls onCancelled. Safe to call more than once.
    void cancel();

    boolean isCancelled();
}