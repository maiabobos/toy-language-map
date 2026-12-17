package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp) implements  IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(varName))
            throw new StatementException("WH: " + varName + " is not declared");
        if (!(symTable.lookup(varName) instanceof RefValue ref))
            throw new StatementException("WH: " + varName + " is not a reference");
        if (!state.getHeap().isDefined(ref.address()))
            throw new StatementException("WH: address " + ref.address() + " is not in the heap");
        IValue value = exp.eval(symTable, state.getHeap());
        if (!value.getType().equals(ref.locationType()))
            throw new StatementException("WH: " + exp + " has type " + value.getType() + ", expected " + ref.locationType());
        state.getHeap().update(ref.address(), value);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("WH: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typeCheck(typeEnv);
        if (!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("wH: the variable has type " + typeVar + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "WH(" + varName + ", " + exp + ")";
    }
}
