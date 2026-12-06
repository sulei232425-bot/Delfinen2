import data.FileHandler;
import domain.Club;
import ui.UserInterface;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Club club = new Club();
        FileHandler fileHandler = new FileHandler(Path.of("."));
        List<String> warnings = fileHandler.load(club);
        for (String warning : warnings) {
            System.out.println(warning);
        }
        new UserInterface(club, fileHandler).start();
    }
}
