package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.repository.IRepository;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean flag) {
        this.repo = repo;
        this.displayFlag = flag;
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList)
            repo.logPrgStateExec(prg);

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);
            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("Unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) repo.logPrgStateExec(prg);
        for (PrgState prg : prgList) display(prg);
        repo.setPrgList(prgList);
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());
        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(PrgState state) {
        if(displayFlag)
            System.out.println(state);
    }

    public boolean runOneRound() throws MyException, InterruptedException {
        if (executor == null)
            executor = Executors.newFixedThreadPool(2);
        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
        if(prgList.isEmpty()) {
            shutdown();
            return false;
        }
        try {
            collectGarbage(prgList);
            oneStepForAllPrg(prgList);
            return true;
        } catch (MyException | InterruptedException e) {
            shutdown();
            throw e;
        }
    }

    public boolean isFinished() {
        return removeCompletedPrg(repo.getPrgList()).isEmpty();
    }

    public List<PrgState> getPrgList() { return repo.getPrgList(); }

    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
}
