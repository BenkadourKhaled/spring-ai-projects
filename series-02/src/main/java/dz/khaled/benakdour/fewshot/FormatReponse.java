package dz.khaled.benakdour.fewshot;

import java.util.regex.Pattern;

public final class FormatReponse {

    // « Réponse : ... » puis, sur une autre ligne, « Source : ... »
    private static final Pattern FORMAT =
            Pattern.compile("(?s)^Réponse : .+?\\RSource : .+$");

    private FormatReponse() {
    }

    public static boolean estValide(String reponse) {
        return reponse != null && FORMAT.matcher(reponse.strip()).matches();
    }
}