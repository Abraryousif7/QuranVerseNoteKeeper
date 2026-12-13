import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class VerseManager implements FileOperations {
    private final File file;
    private final List<QuranVerse> verses = new ArrayList<>();

    public VerseManager(String fileName) {
        this.file = new File(fileName);
    }

    public List<QuranVerse> getVerses() {
        return new ArrayList<>(verses);
    }

    public void addVerse(String surah, int number, String text, String reflection) throws IOException {
        int nextId = 1;
        for (QuranVerse v : verses) {
            nextId = Math.max(nextId, v.getId() + 1);
        }
        verses.add(new QuranVerse(nextId, surah, number, text, reflection));
        saveToFile();
    }

    public boolean updateReflection(int id, String reflection) throws IOException {
        QuranVerse v = findById(id);
        if (v == null) return false;
        v.setReflection(reflection);
        saveToFile();
        return true;
    }

    public QuranVerse findById(int id) {
        for (QuranVerse v : verses) {
            if (v.getId() == id) return v;
        }
        return null;
    }

    public List<QuranVerse> search(String keyword) {
        String key = normalize(keyword);
        List<QuranVerse> result = new ArrayList<>();
        for (QuranVerse v : verses) {
            if (normalize(v.getSurahName()).contains(key)
                    || normalize(v.getVerseText()).contains(key)
                    || normalize(v.getReflection()).contains(key)) {
                result.add(v);
            }
        }
        return result;
    }
  
    private static String normalize(String s) {
        return s.toLowerCase().replaceAll("\\p{Mn}", "");
    }

    @Override
    public void saveToFile() throws IOException {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            for (QuranVerse v : verses) {
                out.write(v.getId() + "|" + escape(v.getSurahName()) + "|" + v.getVerseNumber() + "|"
                        + escape(v.getVerseText()) + "|" + escape(v.getReflection()));
                out.newLine();
            }
        }
    }

    @Override
    public void readFromFile() throws IOException {
        verses.clear();
        if (!file.exists()) return;
        try (BufferedReader in = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                List<String> p = split(line);
                try {
                    if (p.size() != 5) throw new NumberFormatException();
                    verses.add(new QuranVerse(Integer.parseInt(p.get(0).trim()), p.get(1),
                            Integer.parseInt(p.get(2).trim()), p.get(3), p.get(4)));
                } catch (NumberFormatException e) {
                    // Stop here so a later save cannot silently erase the damaged record.
                    throw new IOException("Invalid record on line " + lineNumber + " of " + file.getName());
                }
            }
        }
    }

    @Override
    public void deleteFromFile(int id) throws IOException {
        verses.removeIf(v -> v.getId() == id);
        saveToFile();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }
  
    private static List<String> split(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '|') {
                parts.add(current.toString());
                current.setLength(0);
            } else if (c == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i);
                current.append(next == 'n' ? '\n' : next == 'p' ? '|' : next);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }
}
