package com.procesor.handler;

import com.procesor.interfaces.DataObject;
import com.procesor.interfaces.Message;
import com.procesor.interfaces.Repository;
import com.procesor.model.MessageBuffer;
import com.procesor.repository.FileBasedRepository;
import com.procesor.util.Converter;
import com.procesor.util.RunLengthCodec;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MessageQueueHandler is responsible for processing each message and push it associated queue,
 * and trigger a new thread to invoke operation based on the message...
 * The Deque used as FIFO queue - Messages are added from tail and polled from head
 */

public class MessageQueueHandler {

    private final Repository repository;
    private final ExecutorService executor =
            Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    private final ConcurrentHashMap<String, MessageBuffer> bufferMessages =
            new ConcurrentHashMap<>();

    public MessageQueueHandler(FileBasedRepository repository) {
        this.repository = repository;
    }

    public void validateAndAddToQueue(Message message) {

        MessageBuffer messageBuffer =
                bufferMessages.computeIfAbsent(message.dataObjectId(), key -> new MessageBuffer());
        boolean execute = false;                                // To invoke thread to process the queue...

        if (messageBuffer.isDeleted())                          // DELETE message is received on particular ObjectId,so no further operations are allowed
            return;

        messageBuffer.getMessageQueue().addLast(message);       // Always enqueue the message...

        if (!messageBuffer.isActive()) {                        // Validate if it is being consumed by any thread...
            messageBuffer.setActive(true);
            execute = true;
        }

        if (execute) {
            executor.execute(() ->
                    processMessage(message.dataObjectId(), messageBuffer));
        }
    }

    public void processMessage(String key, MessageBuffer messageBuffer) {

        while (true) {
            Message message;
            /*
                Minimize the lock till we poll the message to make sure the object is used by only one thread.
                We can release the lock after that as the message itself get deleted from queue after polling.
             */
            synchronized (messageBuffer) {
                message = messageBuffer.getMessageQueue().pollFirst();
            }

            if (message == null) {
                messageBuffer.setActive(false);

                if (!messageBuffer.isDeleted()) {
                    bufferMessages.remove(key, messageBuffer);
                }
                return;
            }

            switch (message.type()) {

                case CREATE -> {
                    // No operation performed as requested...
                }
                case DELETE -> {
                    repository.deleteById(key);
                    synchronized (messageBuffer) {
                        messageBuffer.getMessageQueue().clear();
                        messageBuffer.setActive(false);
                        messageBuffer.setDeleted(true);
                    }
                    bufferMessages.remove(key, messageBuffer);
                    System.out.println("Deleted object with ID: " + key);
                    return;
                }
                case COMPRESS -> {
                    DataObject obj = repository.findById(key)
                            .orElseThrow(() -> new IllegalStateException("Object is not available with ID: " + key));
                    if (!obj.isCompressed()) {                              // Validate if data object is already compressed
                        String encoded = RunLengthCodec.encode(obj.getData());
                        obj.setData(Converter.stringToCharStream(encoded));
                        obj.setCompressed(true);
                        repository.save(obj);
                        System.out.println("Encoding is Complete: " + obj.getData());
                    }else {
                        System.out.println("Data object is already Encoded: " + obj.getData());
                    }
                }
                case DECOMPRESS -> {
                    DataObject obj = repository.findById(key)
                            .orElseThrow(() -> new IllegalStateException("Object is not available with ID: " + key));
                    if(obj.isCompressed()) {                                // Validate if data object is already decompressed
                        String decoded = RunLengthCodec.decode(obj.getData());
                        obj.setData(Converter.stringToCharStream(decoded));
                        obj.setCompressed(false);
                        repository.save(obj);
                        System.out.println("Decoding is Complete: " + obj.getData());
                    }else  {
                        System.out.println("Data object is already Decompressed: " + obj.getData());
                    }
                }
            }
        }
    }
}
