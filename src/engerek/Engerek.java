package engerek;

import java.io.IOException;

public class Engerek {

    public static void main(String[] args) {
        try {
            SyntaxAnalyzer parser = new SyntaxAnalyzer("src/input1.txt"); // Default input file
            parser.parse();
            System.out.println("Parsing completed successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

}