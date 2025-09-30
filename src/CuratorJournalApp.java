import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


class LocalDateAdapter extends TypeAdapter<LocalDate> {
    @Override
    public void write(JsonWriter out, LocalDate value) throws IOException {
        out.value(value.toString());
    }

    @Override
    public LocalDate read(JsonReader in) throws IOException {
        return LocalDate.parse(in.nextString());
    }
}

class Address {
    private final String street;
    private final String building;
    private final String apartment;

    public Address(String street, String building, String apartment) {
        this.street = street;
        this.building = building;
        this.apartment = apartment;
    }

    @Override
    public String toString() {
        return street + " буд. " + building + ", кв. " + apartment;
    }
}

class JournalEntry {
    private final String lastName;
    private final String firstName;
    private final LocalDate birthDate;
    private final String phone;
    private final Address address;

    public JournalEntry(String lastName, String firstName, LocalDate birthDate,
                        String phone, Address address) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.address = address;
    }

    @Override
    public String toString() {
        return lastName + " " + firstName +
                ", Дата народження: " + birthDate +
                ", Телефон: " + phone +
                ", Адреса: " + address;
    }
}

public class CuratorJournalApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<JournalEntry> entries = new ArrayList<>();
    private static final String FILE_NAME = "out/journal.json";


    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();

    public static void main(String[] args) {
        loadEntries();

        while (true) {
            System.out.println("\nМеню:");
            System.out.println("1. Додати запис");
            System.out.println("2. Показати всі записи");
            System.out.println("3. Вийти");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> addEntry();
                case "2" -> showEntries();
                case "3" -> {
                    saveEntries();
                    System.out.println("Дані збережено у файл journal.json. Вихід.");
                    return;
                }
                default -> System.out.println("Неправильний вибір!");
            }
        }
    }

    private static void addEntry() {
        System.out.print("Прізвище: ");
        String lastName = scanner.nextLine();
        System.out.print("Ім'я: ");
        String firstName = scanner.nextLine();
        LocalDate birthDate;
        while (true) {
            System.out.print("Дата народження (yyyy-MM-dd): ");
            String dateStr = scanner.nextLine();
            try {
                birthDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Неправильний формат дати. Спробуйте ще раз.");
            }
        }
        String phone;
        while (true) {
            System.out.print("Телефон (+380XXXXXXXXX): ");
            phone = scanner.nextLine();
            if (phone.matches("\\+380\\d{9}")) {
                break;
            } else {
                System.out.println("Неправильний формат телефону. Спробуйте ще раз.");
            }
        }
        System.out.print("Вулиця: ");
        String street = scanner.nextLine();
        System.out.print("Будинок: ");
        String building = scanner.nextLine();
        System.out.print("Квартира: ");
        String apartment = scanner.nextLine();
        Address address = new Address(street, building, apartment);
        JournalEntry entry = new JournalEntry(lastName, firstName, birthDate, phone, address);
        entries.add(entry);
        System.out.println("Запис додано!");
    }

    private static void showEntries() {
        if (entries.isEmpty()) {
            System.out.println("Журнал порожній.");
        } else {
            System.out.println("Записи в журналі:");
            for (JournalEntry entry : entries) {
                System.out.println(entry);
            }
        }
    }

    private static void saveEntries() {
        File outputFile = new File(FILE_NAME);
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (FileWriter writer = new FileWriter(outputFile)) {
            gson.toJson(entries, writer);
        } catch (IOException e) {
            System.out.println("Помилка збереження: " + e.getMessage());
        }
    }

    private static void loadEntries() {
        File inputFile = new File(FILE_NAME);
        if (!inputFile.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(inputFile)) {
            Type listType = new TypeToken<ArrayList<JournalEntry>>() {}.getType();
            List<JournalEntry> loaded = gson.fromJson(reader, listType);

            if (loaded != null) {
                entries.addAll(loaded);
            }
        } catch (IOException e) {
        }
    }
}