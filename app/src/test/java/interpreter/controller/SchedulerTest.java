package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;

class SchedulerTest {
    @TempDir
    Path dir;

    private static ValueExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    // s1; s2; s3 ...  as  (s1; (s2; s3))
    private static IStmt seq(IStmt first, IStmt... rest) {
        if (rest.length == 0)
            return first;
        IStmt tail = seq(rest[0], java.util.Arrays.copyOfRange(rest, 1, rest.length));
        return new CompStmt(first, tail);
    }

    // ---------- removeCompletedPrg ----------

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();                                    // its stack is now empty
        var controller = new Controller(
                new Repository(running, dir.resolve("log.txt").toString()), false);

        List<PrgState> result = controller.removeCompletedPrg(List.of(running, completed));

        assertEquals(List.of(running), result);
    }

    // ---------- Ex11 ----------

    @Test
    void example11GivesTheResultOfTheSpecification() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        var repo = new Repository(main, dir.resolve("log11.txt").toString());

        new Controller(repo, false).allStep();

        // the repository keeps the states of the last round: the child is still there
        PrgState child = repo.getPrgList().stream()
                .filter(p -> p.getId() != main.getId())
                .findFirst().orElseThrow();
        var ref = new RefValue(1, new IntType());

        assertEquals(Map.of("v", new IntValue(10), "a", ref), main.getSymTable().toMap());
        assertEquals(Map.of("v", new IntValue(32), "a", ref), child.getSymTable().toMap());
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());

        // Out {10, 30, 32, 30}: the order may vary, so only the values are compared
        List<IValue> out = main.getOut().toList();
        assertEquals(4, out.size());
        assertEquals(1, Collections.frequency(out, new IntValue(10)));
        assertEquals(2, Collections.frequency(out, new IntValue(30)));
        assertEquals(1, Collections.frequency(out, new IntValue(32)));
    }

    // ---------- garbage collector ----------

    // The main thread forks a child that keeps a copy of a (-> 1), then makes its own a point to a
    // new location, so location 1 is referred to only by the SymTable of the child. While the child
    // waits (nop), the collector runs several times and must not remove location 1.
    @Test
    void aLocationReachableOnlyFromTheSymTableOfAChildIsKept() throws Exception {
        IStmt program = seq(
                new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", num(22)),
                new ForkStmt(seq(new NopStmt(), new PrintStmt(new ReadHeapExp(new VarExp("a"))))),
                new NewStmt("a", num(30)),
                new NopStmt(), new NopStmt(), new NopStmt());
        PrgState main = PrgState.of(program);
        var repo = new Repository(main, dir.resolve("log.txt").toString());

        new Controller(repo, false).allStep();                  // fails if location 1 was collected

        assertEquals(List.of(new IntValue(22)), main.getOut().toList());
    }
}