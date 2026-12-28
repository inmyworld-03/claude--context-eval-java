import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    static AnthropicClient client = AnthropicOkHttpClient.fromEnv();
    static final String MODEL = "claude-sonnet-5-5";
    static final OutputConfig.Effort EFFORT = OutputConfig.Effort.XHIGH;
    static final String FOLDER = "answers-sonnet-5-5-extra";

    static String ask(String question) {
        MessageCreateParams params = MessageCreateParams.builder()
                .model(MODEL)
                .maxTokens(16000L)
                .outputConfig(OutputConfig.builder().effort(EFFORT).build())
                .addUserMessage(question)
                .build();
        Message message = client.messages().create(params);
        StringBuilder reply = new StringBuilder();
        message.content().forEach(block ->
                block.text().ifPresent(t -> reply.append(t.text())));
        return reply.toString();
    }

    public static void main(String[] args) throws Exception {
        List<String> tasks = Files.readAllLines(Path.of("prompts.txt"));
        Files.createDirectories(Path.of(FOLDER));
        for (int i = 0; i < tasks.size(); i++) {
            int n = i + 1;
            System.out.println("Writing case " + n + " of " + tasks.size() + "...");
            String task = tasks.get(i).trim();
            String answer = ask(task);
            Files.writeString(Path.of(FOLDER, "case-" + n + ".txt"),
                    "TASK:\n" + task + "\n\nANSWER (" + MODEL + ", effort " + EFFORT + "):\n" + answer);
        }
        System.out.println("Done! Answers saved in the folder " + FOLDER);
    }
}
