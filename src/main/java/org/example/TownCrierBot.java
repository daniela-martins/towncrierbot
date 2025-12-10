package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import io.github.cdimascio.dotenv.Dotenv;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class TownCrierBot extends TelegramLongPollingBot {

    Dotenv dotenv = Dotenv.load();
    private final String token = dotenv.get("BOT_TOKEN");

    HolidayFetcher fetcher = new HolidayFetcher();

    private final long chatId = -5002321787L;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    @Override
    public String getBotUsername() {
        return "thetowncrierbot";
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        String text = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();

        if (text.equalsIgnoreCase("/holidays")) {
            sendTodayHolidays(chatId);
        }
    }

    private void sendTodayHolidays(long chatId) {
        try {
            List<String> holidays = fetcher.getTodaysHolidays();

            if (holidays == null || holidays.isEmpty()) {
                sendText(chatId, "No special holidays found today.");
                return;
            }

            StringBuilder sb = new StringBuilder("🎉 *Oyez! Oyez! Here are today's holidays:*\n\n");
            for (String h : holidays) {
                sb.append("• ").append(h).append("\n");
            }

            sendText(chatId, sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
            sendText(chatId, "There was an error retrieving today's holidays.");
        }
    }

    private void sendText(long chatId, String text) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText(text);
        msg.setParseMode("Markdown");

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public void scheduleDailyHolidays() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = now.withHour(9).withMinute(0).withSecond(0).withNano(0);

        if (now.isAfter(nextRun)) {
            nextRun = nextRun.plusDays(1);
        }

        long initialDelay = Duration.between(now, nextRun).toSeconds();
        long daily = Duration.ofDays(1).toSeconds();

        scheduler.scheduleAtFixedRate(() -> {
            try {
                sendTodayHolidays(chatId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, initialDelay, daily, TimeUnit.SECONDS);
    }


    public static void main(String[] args) throws Exception {

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);

        TownCrierBot bot = new TownCrierBot();

        botsApi.registerBot(bot);

        bot.scheduleDailyHolidays();

        bot.sendText(bot.chatId, "🔔 Hear Ye! Hear Ye! The Town Crier has arrived! 🔔");
    }


}
