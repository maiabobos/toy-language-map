package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    @Test
    void allExamplesAreWellTyped() throws MyException {
        var programs = List.of(Examples.EX1, Examples.EX4, Examples.EX9, Examples.EX11);
        for (IStmt program : programs) {
            program.typecheck(emptyEnv()); // must not throw
        }
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        IStmt program = new CompStmt(
                new VarDeclStmt("c", new BoolType()),
                new CompStmt(
                        new IfStmt(
                                new VarExp("c"),
                                new VarDeclStmt("x", new IntType()),
                                new VarDeclStmt("x", new IntType())
                        ),
                        new PrintStmt(new VarExp("x"))
                )
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new IfStmt(
                        new RelationalExp(RelOp.LT, new VarExp("v"), new ValueExp(new IntValue(1))),
                        new PrintStmt(new VarExp("v")),
                        new PrintStmt(new ArithExp(
                                ArithOp.ADD,
                                new ValueExp(new BoolValue(true)),
                                new ValueExp(new IntValue(1))
                        ))
                )
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }
}