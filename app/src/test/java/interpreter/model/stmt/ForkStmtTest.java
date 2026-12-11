package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ForkStmtTest {
    private PrgState parent;
    private PrgState child;

    @BeforeEach
    void setUp() throws MyException {
        parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        child = new ForkStmt(body).execute(parent).orElseThrow();
    }

    @Test
    void theChildHasANewIdAndACopyOfTheSymTable() throws MyException {
        assertNotEquals(parent.getId(), child.getId());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(parent.getSymTable().toMap(), child.getSymTable().toMap());   // same entries
    }

    @Test
    void heapFileTableAndOutAreTheSameObjects() {
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
    }

    @Test
    void aChangeOfAVariableInTheChildIsNotSeenByTheParent() throws MyException {
        child.oneStep();                                                  // v = 32 in the child

        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }
}