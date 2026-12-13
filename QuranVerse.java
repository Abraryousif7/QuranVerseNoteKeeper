public class QuranVerse extends Note {
    private String surahName;
    private int verseNumber;
    private String verseText;

    public QuranVerse(int id, String surahName, int verseNumber, String verseText, String reflection) {
        super(id, reflection);
        this.surahName = surahName;
        this.verseNumber = verseNumber;
        this.verseText = verseText;
    }

    public String getSurahName() { return surahName; }
    public void setSurahName(String surahName) { this.surahName = surahName; }
    public int getVerseNumber() { return verseNumber; }
    public void setVerseNumber(int verseNumber) { this.verseNumber = verseNumber; }
    public String getVerseText() { return verseText; }
    public void setVerseText(String verseText) { this.verseText = verseText; }

    @Override
    public String displayDetails() {
        return "[" + getId() + "] " + surahName + " (" + verseNumber + ")\n"
                + verseText + "\n"
                + "Reflection: " + getReflection() + "\n";
    }
}
