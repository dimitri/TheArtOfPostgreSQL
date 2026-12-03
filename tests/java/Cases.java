/**
 * The Java regression tests: each method's name is the name of its
 * expected/*.out file.
 */
public class Cases {

    @Regress.Test
    static void Select() throws Exception {
        Regress.program("data/f1db/Select.java");
    }

    @Regress.Test
    static void SelectExtra() throws Exception {
        Regress.program("data/f1db/SelectExtra.java");
    }

    @Regress.Test
    static void SelectStar() throws Exception {
        Regress.program("data/f1db/SelectStar.java");
    }

    @Regress.Test
    static void fragment_02_01_01() throws Exception {
        Regress.fragment("queries/04-sql-select/14-sql-101/02_01_01.java");
    }

    @Regress.Test
    static void fragment_02_01_04() throws Exception {
        Regress.fragment("queries/04-sql-select/14-sql-101/02_01_04.java");
    }
}
