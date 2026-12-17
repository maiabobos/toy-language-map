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

public record NewStmt(String varName, IExp exp)  implements  IStmt{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symT = state.getSymTable();
        if (!symT.isDefined(varName))
            throw new StatementException("New: " + varName + " is not declared");
        if (!(symT.lookup(varName) instanceof RefValue ref))
            throw new StatementException("New: " + varName + " is not a reference");
        IValue value = exp.eval(symT, state.getHeap());
        if (!value.getType().equals(ref.locationType()))
            throw new StatementException("New: " + exp + " has type " + value.getType() + ", expected " + ref.locationType());
        int address = state.getHeap().allocate(value);
        symT.update(varName, new RefValue(address, ref.locationType()));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("Variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typeCheck(typeEnv);
        if (!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("New: the variable has type " + typeVar + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "New(" + varName + ", " + exp + ")";
    }
}
