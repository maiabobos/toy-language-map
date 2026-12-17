package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements  IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IDictionary<String, IValue> symT = state.getSymTable();
        var heap = state.getHeap();
        if (!symT.isDefined(varName))
            throw new StatementException("ReadFile: " + varName + " is not defined");
        if (!(symT.lookup(varName) instanceof IntValue))
            throw new StatementException("ReadFile: " + varName + " does not have type int");

        if (!(exp.eval(symT, heap) instanceof StringValue filename))
            throw new StatementException("ReadFile: " + exp + " is not a string");
        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(filename))
            throw new StatementException("ReadFile: " + filename + " is not open");

        BufferedReader reader = fileTable.lookup(filename);
        int n;
        try {
            String line = reader.readLine();
            n = (line == null) ? 0 : Integer.parseInt(line.strip());
        } catch (IOException e) {
            throw new StatementException("ReadFile: cannot read from " + filename + ": " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new StatementException("ReadFile: the line read from " + filename + " is not an integer (" + e.getMessage() + ")");
        }
        symT.update(varName, new IntValue(n));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType typeExp = exp.typeCheck(typeEnv);
        if (!typeExp.equals(new StringType()))
            throw new TypeCheckException("ReadFile: the file path expression is not a string");
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("ReadFile: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        if (!typeVar.equals(new IntType()))
            throw new TypeCheckException("ReadFile: variable " + varName + " is not an integer");
        return typeEnv;
    }

    @Override
    public String toString() {
        return "ReadFile(" + exp + ", " + varName + ")";
    }
}
