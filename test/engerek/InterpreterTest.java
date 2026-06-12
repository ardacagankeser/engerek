package engerek;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import engerek.ast.ProgramNode;
import engerek.interpreter.Interpreter;

/**
 * End-to-end tests for the Engerek language: source string in, output out.
 * Exercises the Faz 0 features (multi-statement blocks, source-string lexing,
 * comments, unary minus, modulo).
 */
public class InterpreterTest {

    /** Runs Engerek source code and returns the produced output. */
    private String run(String source) throws Exception {
        SyntaxAnalyzer parser = SyntaxAnalyzer.fromSource(source);
        ProgramNode program = parser.parse();
        return new Interpreter().execute(program);
    }

    @Test
    @DisplayName("Tek satır yazdırma çalışır")
    void singlePrint() throws Exception {
        assertEquals("5\n", run("yazdır(5)"));
    }

    @Test
    @DisplayName("while döngüsü gövdesinde birden fazla deyim çalışır")
    void multiStatementWhileBody() throws Exception {
        String src = "tanım s = 0\n"
                + "iken (s < 3)\n"
                + "    yazdır(s)\n"
                + "    s = s + 1\n"
                + "son\n";
        assertEquals("0\n1\n2\n", run(src));
    }

    @Test
    @DisplayName("for döngüsü gövdesinde birden fazla deyim çalışır")
    void multiStatementForBody() throws Exception {
        String src = "tanım i = 0\n"
                + "tanım toplam = 0\n"
                + "için(i = 0, i < 4, i = i + 1)\n"
                + "    yazdır(i)\n"
                + "    toplam = toplam + i\n"
                + "son\n"
                + "yazdır(toplam)\n";
        assertEquals("0\n1\n2\n3\n6\n", run(src));
    }

    @Test
    @DisplayName("eğer gövdesinde birden fazla deyim çalışır")
    void multiStatementIfBody() throws Exception {
        String src = "tanım x = 1\n"
                + "eğer (x > 0) ise\n"
                + "    yazdır(\"pozitif\")\n"
                + "    yazdır(x)\n"
                + "son\n";
        assertEquals("pozitif\n1\n", run(src));
    }

    @Test
    @DisplayName("eğer/değilse dalı çalışır")
    void ifElseBranch() throws Exception {
        String src = "tanım x = -2\n"
                + "eğer (x > 0) ise\n"
                + "    yazdır(\"pozitif\")\n"
                + "değilse\n"
                + "    yazdır(\"negatif\")\n"
                + "son\n";
        assertEquals("negatif\n", run(src));
    }

    @Test
    @DisplayName("yoksa (else-if) zinciri doğru dalı seçer")
    void yoksaElseIfChain() throws Exception {
        String tpl = "tanım p = %d\n"
                + "eğer (p >= 90) ise\n"
                + "    yazdır(\"A\")\n"
                + "yoksa (p >= 70) ise\n"
                + "    yazdır(\"B\")\n"
                + "değilse\n"
                + "    yazdır(\"F\")\n"
                + "son\n";
        assertEquals("A\n", run(String.format(tpl, 95)));
        assertEquals("B\n", run(String.format(tpl, 75)));
        assertEquals("F\n", run(String.format(tpl, 40)));
    }

    @Test
    @DisplayName("Tekli eksi (negatif sayılar) çalışır")
    void unaryMinus() throws Exception {
        assertEquals("-5\n", run("yazdır(-5)"));
        assertEquals("6\n", run("tanım a = -3\nyazdır(a * -2)"));
        assertEquals("13\n", run("yazdır(10 - -3)"));
    }

    @Test
    @DisplayName("Modülo operatörü çalışır")
    void modulo() throws Exception {
        assertEquals("1\n", run("yazdır(10 % 3)"));
        assertEquals("0\n", run("yazdır(9 % 3)"));
    }

    @Test
    @DisplayName("Yorum satırları yok sayılır (tam satır ve satır sonu)")
    void comments() throws Exception {
        String src = "// bu bir yorum satırı\n"
                + "tanım x = 5 // satır sonu yorumu\n"
                + "yazdır(x)\n";
        assertEquals("5\n", run(src));
    }

    @Test
    @DisplayName("değişken ve tanım eş anlamlıdır")
    void degiskenAliasForTanim() throws Exception {
        assertEquals("3\n", run("değişken a = 3\nyazdır(a)"));
        assertEquals("3\n", run("tanım b = 3\nyazdır(b)"));
    }

    @Test
    @DisplayName("String birleştirme çalışır")
    void stringConcatenation() throws Exception {
        String src = "tanım ad = \"Mustafa\"\n"
                + "yazdır(ad + \" Kemal\")\n";
        assertEquals("Mustafa Kemal\n", run(src));
    }

    @Test
    @DisplayName("Tanımlanmamış değişken Türkçe hata verir")
    void undefinedVariableThrows() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> run("yazdır(yok)"));
        assertEquals("Hata: 'yok' tanımlanmamış", ex.getMessage());
    }

    @Test
    @DisplayName("Sıfıra bölme Türkçe hata verir")
    void divideByZeroThrows() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> run("yazdır(5 / 0)"));
        assertEquals("Hata: Sıfıra bölme hatası", ex.getMessage());
    }
}
