package net.tuchnyak.exception;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class UploadedFileProcessingException extends PersonalHubException {

    public UploadedFileProcessingException(String message, Throwable e) {
        super(message, e);
    }

}
