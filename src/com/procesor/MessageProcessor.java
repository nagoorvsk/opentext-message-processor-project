package com.procesor;

import com.procesor.handler.MessageQueueHandler;
import com.procesor.interfaces.Message;
import com.procesor.interfaces.MessageSequence;
import com.procesor.model.InputMessage;
import com.procesor.repository.FileBasedRepository;
import com.procesor.util.Converter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static com.procesor.interfaces.Message.Type.*;

/**
 * This class loads
 *      --> data objects temporarily in temporary files and store it in a HashMap like a Cache
 *      --> creates a list with messages
 * and invoke associate method for further processing
 */
public class MessageProcessor implements MessageSequence {


    public static void main(String[] args) throws IOException {

        MessageProcessor processor = new MessageProcessor();

        // Create a temporary directory and preload messages...
        Path root = Files.createTempDirectory("repo-root");
        FileBasedRepository repo = new FileBasedRepository(root);
        processor.addMessageToFile(repo);
        System.out.println("Working Directory is : " + root.toAbsolutePath());

        // Create a Stream of preloaded messages...
        Stream<Message> messages = processor.getMessages();

        MessageQueueHandler dispatcher = new MessageQueueHandler(repo);

        messages.forEach(dispatcher::validateAndAddToQueue);
    }

    @Override
    public Stream<Message> getMessages() {
        List<Message> messages = List.of(
//                new InputMessage("1", COMPRESS),
//                new InputMessage("2", DECOMPRESS),
//                new InputMessage("1", COMPRESS),
//                new InputMessage("3", COMPRESS),
                new InputMessage("4", DELETE),
                new InputMessage("4", COMPRESS),
               // new InputMessage("4", DECOMPRESS),
                new InputMessage("4", DELETE),
                new InputMessage("4", DECOMPRESS));
        return messages.stream();
    }

    public void addMessageToFile(FileBasedRepository repo){
        repo.addData("1", Converter.stringToCharStream("AAabBBBCccDDdddDDEEE"), false);
        repo.addData("2", Converter.stringToCharStream("Hel2o3Wo3rld"), true);
        repo.addData("3", Converter.stringToCharStream("AABBCCDDEEFFGGHHIIJJKKLL"), false);
        repo.addData("4", Converter.stringToCharStream("abcd"), false);
    }
}