package World;

public class WorldRep {

    public static final char[][] SMALL_BUILDING = {
            {'B','B','B','B','B'},
            {'B','G','G','G','B'},
            {'B','G','T','G','D'},
            {'B','G','G','G','B'},
            {'B','B','B','D','B'}
    };

    public static final char[][] STREET_HORIZONTAL = {
            {'G','G','G','G','G','G','G'},
            {'R','R','R','R','R','R','R'},
            {'R','R','R','R','R','R','R'},
            {'G','G','G','G','G','G','G'}
    };


    public static final char[][] STREET_VERTICAL = {
            {'G','R','R','G'},
            {'G','R','R','G'},
            {'G','R','R','G'},
            {'G','R','R','G'},
            {'G','R','R','G'},
            {'G','R','R','G'}
    };


    public static final char[][] INTERSECTION_CROSS = {
            {'G','G','R','R','G','G'},
            {'G','G','R','R','G','G'},
            {'R','R','R','R','R','R'},
            {'R','R','R','R','R','R'},
            {'G','G','R','R','G','G'},
            {'G','G','R','R','G','G'}
    };

    public static final char[][] INTERSECTION_T = {
            {'G','G','R','R','G','G'},
            {'G','G','R','R','G','G'},
            {'R','R','R','R','R','R'},
            {'R','R','R','R','R','R'},
            {'G','G','G','G','G','G'},
            {'G','G','G','G','G','G'}
    };

    public static final char[][] STORE_SMALL = {
            {'B','B','B'},
            {'B','G','D'},
            {'B','B','B'}
    };

    public static final char[][] CITY_BLOCK = {
            {'B','B','B','B','B','G','R','R','G','B','B','B','B','B'},
            {'B','G','G','G','B','G','R','R','G','B','G','G','G','B'},
            {'B','G','D','G','B','G','R','R','G','B','G','D','G','B'},
            {'B','G','G','G','B','G','R','R','G','B','G','G','G','B'},
            {'B','B','B','B','B','G','R','R','G','B','B','B','B','B'}
    };

    public static final char[][] ALLEY = {
            {'B','B','B','B'},
            {'B','G','G','B'},
            {'B','G','G','B'},
            {'B','B','B','B'}
    };

    public static final char[][] FOREST = {
            {'g','T','g','T','g'},
            {'T','g','T','g','T'},
            {'g','T','g','T','g'},
            {'T','g','T','G','T'},
            {'g','T','g','T','g'}
    };





}
