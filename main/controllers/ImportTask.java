package controllers;

//A handle for one running import. ImportService.start() gives one
public interface ImportTask
{
    //Asks the import to stop. returns right away; the worker thread notices
    //later and calls onCancelled. Safe to call more than once.
    void cancel();

    boolean isCancelled();
}
