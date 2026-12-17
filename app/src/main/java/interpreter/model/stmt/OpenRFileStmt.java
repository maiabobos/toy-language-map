package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if(!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("OpenRFile: " + exp + " is not a string");
        var fileTable = state.getFileTable();
        if (fileTable.isDefined(fileName))
            throw new StatementException("OpenRFile: " + fileName + " is already open");
        try {
            var reader = new BufferedReader(new FileReader(fileName.s()));
            fileTable.put(fileName, reader);
        } catch (IOException e) {
            throw new StatementException("OpenRFile: cannot open " + fileName + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType typeExp = exp.typeCheck(typeEnv);
        if (!typeExp.equals(new StringType()))
            throw new TypeCheckException("OpenRFile: the argument of " + this + " is not a string");
        return typeEnv;
    }

    @Override
    public String toString() {
        return "OpenRFile(" + exp + ")";
    }
}
