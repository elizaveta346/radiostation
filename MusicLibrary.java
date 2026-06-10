import java.util.ArrayList;

public class MusicLibrary {
    private ArrayList<MusicTrack> tracks;

    public MusicLibrary() {
        this.tracks = new ArrayList<>();
        initDemoTracks();
    }

    public ArrayList<MusicTrack> getTracks() {
        return tracks;
    }

    public int sizeMusicLibrary() {
        return tracks.size();
    }

    //фильтрация по жанру
    public ArrayList<MusicTrack> getByGenre(String genre) {
        ArrayList<MusicTrack> result = new ArrayList<>();
        for (MusicTrack track : tracks) {
            if (track.getGenre().equals(genre)) {
                result.add(track);
            }
        }
        return result;
    }

    //топ треков по рейтингу
    public ArrayList<MusicTrack> getTopTracks(int n) {
        ArrayList<MusicTrack> sorted = new ArrayList<>(tracks);
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                if (sorted.get(j).getRating() < sorted.get(j + 1).getRating()) {
                    MusicTrack temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        ArrayList<MusicTrack> result = new ArrayList<>();
        for (int i = 0; i < Math.min(n, sorted.size()); i++) {
            result.add(sorted.get(i));
        }
        return result;
    }

    //средний рейтинг по жанру
    public String getAverageRatingByGenre() {
        ArrayList<String> genres = new ArrayList<>();
        for (MusicTrack track : tracks) {
            if (!genres.contains(track.getGenre())) {
                genres.add(track.getGenre());
            }
        }

        String result = "";

        for (String genre : genres) {
            double sum = 0;
            int count = 0;
            for (MusicTrack track : tracks) {
                if (track.getGenre().equals(genre)) {
                    sum = sum + track.getRating();
                    count ++;
                }
            }

            if (count > 0) {
                result = result + genre + ": " + String.format("%.1f", sum / count) + "\n";
            }
        }
        return result;
    }

    //создание треков по жанрам
    private void addTracksByGenre(String genre, String[][] tracksData, int totalDays) {
        for (int i = 0; i < tracksData.length; i++) {
            String[] trackInfo = tracksData[i];

            String title = trackInfo[0];
            String artist = trackInfo[1];
            String album = trackInfo[2];

            int duration = 180 + (int)(Math.random() * 300);

            MusicTrack newTrack = new MusicTrack(title, genre, artist, artist, album, duration, totalDays);
            tracks.add(newTrack);
        }
    }

    //списки треков
    private void initDemoTracks() {
        addTracksByGenre("рок", new String[][]{
                {"Bohemian Rhapsody", "Queen", "A Night at the Opera"},
                {"We Will Rock You", "Queen", "News of the World"},
                {"Stairway to Heaven", "Led Zeppelin", "Led Zeppelin IV"},
                {"Smells Like Teen Spirit", "Nirvana", "Nevermind"},
                {"Hotel California", "Eagles", "Hotel California"},
                {"Back in Black", "AC/DC", "Back in Black"},
                {"Sweet Child O' Mine", "Guns N' Roses", "Appetite for Destruction"},
                {"Imagine", "John Lennon", "Imagine"},
                {"Paint It Black", "Rolling Stones", "Aftermath"},
                {"Wish You Were Here", "Pink Floyd", "Wish You Were Here"},
                {"Come Together", "The Beatles", "Abbey Road"},
                {"Livin' on a Prayer", "Bon Jovi", "Slippery When Wet"},
                {"Born to Be Wild", "Steppenwolf", "Steppenwolf"},
                {"Paranoid", "Black Sabbath", "Paranoid"},
                {"Whole Lotta Love", "Led Zeppelin", "Led Zeppelin II"},
                {"Smoke on the Water", "Deep Purple", "Machine Head"},
                {"Highway to Hell", "AC/DC", "Highway to Hell"},
                {"Dream On", "Aerosmith", "Aerosmith"},
                // Новые
                {"Thunderstruck", "AC/DC", "The Razors Edge"},
                {"Jump", "Van Halen", "1984"},
                {"November Rain", "Guns N' Roses", "Use Your Illusion I"},
                {"Black Hole Sun", "Soundgarden", "Superunknown"},
                {"Creep", "Radiohead", "Pablo Honey"},
                {"Californication", "Red Hot Chili Peppers", "Californication"},
        }, 7);

        addTracksByGenre("поп", new String[][]{
                {"Billie Jean", "Michael Jackson", "Thriller"},
                {"Like a Virgin", "Madonna", "Like a Virgin"},
                {"Shape of You", "Ed Sheeran", "÷"},
                {"Toxic", "Britney Spears", "In the Zone"},
                {"Baby One More Time", "Britney Spears", "Baby One More Time"},
                {"Bad Guy", "Billie Eilish", "When We All Fall Asleep"},
                {"Rolling in the Deep", "Adele", "21"},
                {"Uptown Funk", "Mark Ronson", "Uptown Special"},
                {"Blinding Lights", "The Weeknd", "After Hours"},
                {"Shake It Off", "Taylor Swift", "1989"},
                {"Happy", "Pharrell Williams", "G I R L"},
                {"Get Lucky", "Daft Punk", "Random Access Memories"},
                {"Beat It", "Michael Jackson", "Thriller"},
                {"Like a Prayer", "Madonna", "Like a Prayer"},
                {"Poker Face", "Lady Gaga", "The Fame"},
                {"Dancing Queen", "ABBA", "Arrival"},
                {"Waterloo", "ABBA", "Waterloo"},
                {"Sorry", "Justin Bieber", "Purpose"},
                // Новые
                {"Bad Romance", "Lady Gaga", "The Fame Monster"},
                {"Hello", "Adele", "25"},
                {"Levitating", "Dua Lipa", "Future Nostalgia"},
                {"Flowers", "Miley Cyrus", "Endless Summer Vacation"},
                {"As It Was", "Harry Styles", "Harry's House"},
                {"Stay", "The Kid LAROI & Justin Bieber", "F*ck Love"},
        }, 7);

        addTracksByGenre("джаз", new String[][]{
                {"Take Five", "Dave Brubeck", "Time Out"},
                {"So What", "Miles Davis", "Kind of Blue"},
                {"Feeling Good", "Nina Simone", "I Put a Spell on You"},
                {"My Favorite Things", "John Coltrane", "My Favorite Things"},
                {"All Blues", "Miles Davis", "Kind of Blue"},
                {"Round Midnight", "Thelonious Monk", "Round Midnight"},
                {"Summertime", "Ella Fitzgerald", "Porgy and Bess"},
                {"What a Wonderful World", "Louis Armstrong", "What a Wonderful World"},
                // Новые
                {"Fly Me to the Moon", "Frank Sinatra", "It Might as Well Be Swing"},
                {"Misty", "Erroll Garner", "Contrasts"},
                {"In a Sentimental Mood", "Duke Ellington", "In a Sentimental Mood"},
                {"Giant Steps", "John Coltrane", "Giant Steps"},
        }, 7);

        addTracksByGenre("классика", new String[][]{
                {"Fur Elise", "Beethoven", "Bagatelles"},
                {"Moonlight Sonata", "Beethoven", "Piano Sonatas"},
                {"The Four Seasons", "Vivaldi", "The Four Seasons"},
                {"Eine Kleine Nachtmusik", "Mozart", "Serenades"},
                {"Symphony No. 5", "Beethoven", "Symphonies"},
                {"Clair de Lune", "Debussy", "Suite Bergamasque"},
                {"Ride of the Valkyries", "Wagner", "Die Walkure"},
                {"Canon in D", "Pachelbel", "Canon in D"},
                // Новые
                {"Nocturne Op. 9 No. 2", "Chopin", "Nocturnes"},
                {"Ave Maria", "Schubert", "Ave Maria"},
                {"Toccata and Fugue in D minor", "Bach", "Toccata and Fugue"},
                {"The Nutcracker Suite", "Tchaikovsky", "The Nutcracker"},
        }, 7);

        addTracksByGenre("электроника", new String[][]{
                {"Strobe", "deadmau5", "For Lack of a Better Name"},
                {"Sandstorm", "Darude", "Before the Storm"},
                {"Levels", "Avicii", "Levels"},
                {"Wake Me Up", "Avicii", "True"},
                {"Animals", "Martin Garrix", "Gold Skies"},
                {"Titanium", "David Guetta", "Nothing but the Beat"},
                {"Scary Monsters", "Skrillex", "Scary Monsters"},
                {"Clarity", "Zedd", "Clarity"},
                // Новые
                {"In the Name of Love", "Martin Garrix & Bebe Rexha", "In the Name of Love"},
                {"The Middle", "Zedd & Maren Morris & Grey", "The Middle"},
                {"This Is What It Feels Like", "Armin van Buuren", "Intense"},
                {"Adagio for Strings", "Tiësto", "Adagio for Strings"},
        }, 7);

        addTracksByGenre("блюз", new String[][]{
                {"The Thrill Is Gone", "B.B. King", "Completely Well"},
                {"Pride and Joy", "Stevie Ray Vaughan", "Texas Flood"},
                {"Crossroads", "Robert Johnson", "King of the Delta Blues"},
                {"Stormy Monday", "T-Bone Walker", "T-Bone Blues"},
                {"Red House", "Jimi Hendrix", "Are You Experienced"},
                {"Sweet Home Chicago", "Robert Johnson", "The Complete Recordings"},
                {"Hoochie Coochie Man", "Muddy Waters", "Hoochie Coochie Man"},
                {"Born Under a Bad Sign", "Albert King", "Born Under a Bad Sign"},
                // Новые
                {"I'd Rather Go Blind", "Etta James", "Tell Mama"},
                {"Damn Right I've Got the Blues", "Buddy Guy", "Damn Right I've Got the Blues"},
                {"Texas Flood", "Stevie Ray Vaughan", "Texas Flood"},
                {"Smokestack Lightning", "Howlin' Wolf", "Smokestack Lightning"},
        }, 7);

        addTracksByGenre("фолк", new String[][]{
                {"Blowin' in the Wind", "Bob Dylan", "The Freewheelin'"},
                {"The Sound of Silence", "Simon & Garfunkel", "Sounds of Silence"},
                {"Hallelujah", "Leonard Cohen", "Various Positions"},
                {"Scarborough Fair", "Simon & Garfunkel", "Parsley, Sage"},
                {"Country Roads", "John Denver", "Poems, Prayers & Promises"},
                {"The Times They Are a-Changin'", "Bob Dylan", "The Times They Are a-Changin'"},
                {"This Land Is Your Land", "Woody Guthrie", "This Land Is Your Land"},
                {"Where Have All the Flowers Gone", "Pete Seeger", "Where Have All the Flowers Gone"},
                // Новые
                {"Mr. Tambourine Man", "Bob Dylan", "Bringing It All Back Home"},
                {"Bridge Over Troubled Water", "Simon & Garfunkel", "Bridge Over Troubled Water"},
                {"Wagon Wheel", "Old Crow Medicine Show", "Old Crow Medicine Show"},
                {"The Boxer", "Simon & Garfunkel", "Bridge Over Troubled Water"},
        }, 7);

        addTracksByGenre("металл", new String[][]{
                {"Master of Puppets", "Metallica", "Master of Puppets"},
                {"The Number of the Beast", "Iron Maiden", "The Number of the Beast"},
                {"Ace of Spades", "Motörhead", "Ace of Spades"},
                {"Holy Diver", "Dio", "Holy Diver"},
                {"Run to the Hills", "Iron Maiden", "The Number of the Beast"},
                {"One", "Metallica", "And Justice for All"},
                {"Enter Sandman", "Metallica", "Metallica"},
                {"Crazy Train", "Ozzy Osbourne", "Blizzard of Ozz"},
                // Новые
                {"Fear of the Dark", "Iron Maiden", "Fear of the Dark"},
                {"Symphony of Destruction", "Megadeth", "Countdown to Extinction"},
                {"Raining Blood", "Slayer", "Reign in Blood"},
                {"Chop Suey!", "System of a Down", "Toxicity"},
        }, 7);

        addTracksByGenre("рэп", new String[][]{
                {"Lose Yourself", "Eminem", "8 Mile"},
                {"Nuthin' But a G Thang", "Dr. Dre", "The Chronic"},
                {"Juicy", "Notorious B.I.G.", "Ready to Die"},
                {"California Love", "2Pac", "All Eyez on Me"},
                {"Sicko Mode", "Travis Scott", "Astroworld"},
                {"God's Plan", "Drake", "Scorpion"},
                {"HUMBLE.", "Kendrick Lamar", "DAMN."},
                {"Old Town Road", "Lil Nas X", "7"},
                // Новые
                {"In Da Club", "50 Cent", "Get Rich or Die Tryin'"},
                {"Hotline Bling", "Drake", "Views"},
                {"Alright", "Kendrick Lamar", "To Pimp a Butterfly"},
                {"Gangsta's Paradise", "Coolio", "Gangsta's Paradise"},
        }, 7);
    }

}