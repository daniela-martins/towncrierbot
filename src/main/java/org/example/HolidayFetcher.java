package org.example;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HolidayFetcher {

    private static final String URL = "https://www.checkiday.com/";


    public List<String> getTodaysHolidays() throws IOException {

        List<String> holidays = new ArrayList<>();

        Document doc = Jsoup.connect(URL)
                .userAgent("Mozilla/5.0 (compatible; org.example.TownCrierBot/1.0)")
                .timeout(15000)
                .get();

        Elements items = doc.select("div.holiday h2");

        for (Element e : items) {
            String name = e.text().trim();

            if (name.toLowerCase().startsWith("on this day")) continue;
            if (!name.toLowerCase().contains("day")) continue;

            if (!name.isEmpty() && !holidays.contains(name)) {
                holidays.add(name);
            }
        }

        return holidays;
    }

    public static void main(String[] args) throws Exception {
        HolidayFetcher fetcher = new HolidayFetcher();

        List<String> today = fetcher.getTodaysHolidays();

        System.out.println("Holidays today:");
        if (today.isEmpty()) {
            System.out.println("(None found)");
        } else {
            today.forEach(h -> System.out.println("• " + h));
        }
    }
}
