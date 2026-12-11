package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record ArithExp(ArithOp op, IExp left, IExp right) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(left.eval(symTable, heap) instanceof IntValue(int n1)))
            throw new ExpressionException("First operand is not an integer");
        if (!(right.eval(symTable, heap) instanceof IntValue(int n2)))
            throw new ExpressionException("Second operand is not an integer");
        return switch (op) {
            case ADD -> new IntValue(n1 + n2);
            case SUB -> new IntValue(n1 - n2);
            case MUL -> new IntValue(n1 * n2);
            case DIV -> {
                if (n2 == 0)
                    throw new ExpressionException("Division by zero");
                yield new IntValue(n1 / n2);
            }
        };
    }

    @Override
    public IType typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typeCheck(typeEnv);
        IType t2 = right.typeCheck(typeEnv);

        if (!t1.equals(new IntType()))
            throw new TypeCheckException("First operand of " + this + " is not an integer");
        if (!t2.equals(new IntType()))
            throw new TypeCheckException("Second operand of " + this + " is not an integer");
        return new IntType();
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}
