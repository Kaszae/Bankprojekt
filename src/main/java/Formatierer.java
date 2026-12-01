import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

public class Formatierer {
    public static void main(String args[]) throws IOException {

        int ganzeZahl = 42000;
        double dezimalZahl = 39.123234;

        LocalDate heute = LocalDate.now();
        LocalTime jetzt = LocalTime.now();

        try(FileWriter fw = new FileWriter("formatiert.txt"); PrintWriter pw = new PrintWriter(fw)) {
            // 1
            pw.printf("%d%n", ganzeZahl);
            pw.printf("%012d%n", ganzeZahl);
            pw.printf("%+,d%n", ganzeZahl);
            pw.printf("%X%n", ganzeZahl);
            pw.printf("%f%n", dezimalZahl);

            // 6
            pw.printf("%+f%n", dezimalZahl);
            pw.printf("%e%n", dezimalZahl);
            pw.printf(Locale.US, "%.2f%n", dezimalZahl);
            pw.printf("%d %tB %tY (%ta)%n",
                    heute.getDayOfMonth(), heute, heute, heute);
            pw.printf(Locale.FRANCE, "%td.%tm.%ty %tA%n",
                    heute, heute, heute, heute);
            pw.printf(Locale.ENGLISH, "%tl:%tM %tp%n",
                    jetzt, jetzt, jetzt);
        }
    }
}
