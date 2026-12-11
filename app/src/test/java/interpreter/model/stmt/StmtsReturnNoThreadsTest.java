package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

class StatementsReturnNoThreadTest {
    @TempDir
    Path dir;

    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @AfterEach
    void closeOpenFiles() throws IOException {
        for (BufferedReader reader : state.getFileTable().toMap().values())
            reader.close();
    }

    private static ValueExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private static void assertNoNewThread(Optional<PrgState> result) {
        assertTrue(result.isEmpty());
    }

    @Test
    void varDeclReturnsEmpty() throws MyException {
        assertNoNewThread(new VarDeclStmt("v", new IntType()).execute(state));
    }

    @Test
    void assignReturnsEmpty() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        assertNoNewThread(new AssignStmt("v", num(2)).execute(state));
    }

    @Test
    void printReturnsEmpty() throws MyException {
        assertNoNewThread(new PrintStmt(num(1)).execute(state));
    }

    @Test
    void compReturnsEmpty() throws MyException {
        assertNoNewThread(new CompStmt(new NopStmt(), new NopStmt()).execute(state));
    }

    @Test
    void ifReturnsEmpty() throws MyException {
        var cond = new ValueExp(new BoolValue(true));
        assertNoNewThread(new IfStmt(cond, new NopStmt(), new NopStmt()).execute(state));
    }

    @Test
    void nopReturnsEmpty() throws MyException {
        assertNoNewThread(new NopStmt().execute(state));
    }

    @Test
    void openRFileReturnsEmpty() throws Exception {
        Path file = dir.resolve("test.in");
        Files.writeString(file, "5\n");
        var name = new ValueExp(new StringValue(file.toString()));

        assertNoNewThread(new OpenRFileStmt(name).execute(state));
    }

    @Test
    void readFileReturnsEmpty() throws Exception {
        Path file = dir.resolve("test.in");
        Files.writeString(file, "5\n");
        var name = new ValueExp(new StringValue(file.toString()));
        new OpenRFileStmt(name).execute(state);
        new VarDeclStmt("c", new IntType()).execute(state);

        assertNoNewThread(new ReadFileStmt(name, "c").execute(state));
    }

    @Test
    void closeRFileReturnsEmpty() throws Exception {
        Path file = dir.resolve("test.in");
        Files.writeString(file, "5\n");
        var name = new ValueExp(new StringValue(file.toString()));
        new OpenRFileStmt(name).execute(state);

        assertNoNewThread(new CloseRFileStmt(name).execute(state));
    }

    @Test
    void newReturnsEmpty() throws MyException {
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertNoNewThread(new NewStmt("v", num(20)).execute(state));
    }

    @Test
    void writeHeapReturnsEmpty() throws MyException {
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        new NewStmt("v", num(20)).execute(state);
        assertNoNewThread(new WriteHeapStmt("v", num(30)).execute(state));
    }

    @Test
    void whileReturnsEmpty() throws MyException {
        var cond = new ValueExp(new BoolValue(false));
        assertNoNewThread(new WhileStmt(cond, new NopStmt()).execute(state));
    }
}