import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.RootCommitJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain-Java smoke test for the compat transaction layer (no Minecraft needed).
 * Run: see docs/PORTING.md
 */
public class TransactionSmokeTest {

    static int failures;

    static class IntJournal extends SnapshotJournal<Integer> {
        int value;
        final List<Integer> rootCommits = new ArrayList<>();

        IntJournal(int value) {
            this.value = value;
        }

        void set(TransactionContext tx, int newValue) {
            updateSnapshots(tx);
            value = newValue;
        }

        @Override
        protected Integer createSnapshot() {
            return value;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            value = snapshot;
        }

        @Override
        protected void onRootCommit(Integer originalState) {
            rootCommits.add(originalState);
        }
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }

    static boolean throwsISE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        // 1. root commit keeps changes and reports original state once
        IntJournal j = new IntJournal(1);
        try (Transaction tx = Transaction.openRoot()) {
            j.set(tx, 2);
            j.set(tx, 3);
            tx.commit();
        }
        check("root commit keeps value", j.value == 3);
        check("onRootCommit gets original state exactly once", j.rootCommits.equals(List.of(1)));

        // 2. root abort (close without commit) reverts
        j = new IntJournal(1);
        try (Transaction tx = Transaction.openRoot()) {
            j.set(tx, 5);
        }
        check("root abort reverts", j.value == 1 && j.rootCommits.isEmpty());

        // 3. nested abort reverts only the nested change; outer commit keeps the earlier one
        j = new IntJournal(1);
        try (Transaction outer = Transaction.openRoot()) {
            j.set(outer, 2);
            try (Transaction inner = Transaction.open(outer)) {
                j.set(inner, 3);
            }
            check("nested abort reverts to outer value", j.value == 2);
            outer.commit();
        }
        check("outer commit after nested abort keeps outer change", j.value == 2 && j.rootCommits.equals(List.of(1)));

        // 4. nested commit then outer abort reverts everything
        j = new IntJournal(1);
        try (Transaction outer = Transaction.openRoot()) {
            j.set(outer, 2);
            try (Transaction inner = Transaction.open(outer)) {
                j.set(inner, 3);
                inner.commit();
            }
            check("nested commit visible in outer", j.value == 3);
        }
        check("outer abort reverts nested commits too", j.value == 1 && j.rootCommits.isEmpty());

        // 5. journal first touched inside nested tx; nested commit, outer abort
        j = new IntJournal(1);
        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction inner = Transaction.open(outer)) {
                j.set(inner, 9);
                inner.commit();
            }
        }
        check("snapshot inherited by parent on nested commit, revert on outer abort", j.value == 1);

        // 6. same, but outer commits: original state from before the nested tx
        j = new IntJournal(1);
        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction inner = Transaction.open(outer)) {
                j.set(inner, 9);
                inner.commit();
            }
            outer.commit();
        }
        check("inherited snapshot reported on root commit", j.value == 9 && j.rootCommits.equals(List.of(1)));

        // 7. three levels deep, mixed
        j = new IntJournal(0);
        try (Transaction a = Transaction.openRoot()) {
            j.set(a, 1);
            try (Transaction b = Transaction.open(a)) {
                j.set(b, 2);
                try (Transaction c = Transaction.open(b)) {
                    j.set(c, 3);
                    c.commit();
                }
                check("3-level: c commit visible", j.value == 3);
                // b aborts
            }
            check("3-level: b abort reverts to a's value", j.value == 1);
            a.commit();
        }
        check("3-level: final", j.value == 1 && j.rootCommits.equals(List.of(0)));

        // 8. RootCommitJournal
        int[] ran = {0};
        try (Transaction tx = Transaction.openRoot()) {
            new RootCommitJournal(() -> ran[0]++).updateSnapshots(tx);
            tx.commit();
        }
        check("RootCommitJournal runs on commit", ran[0] == 1);
        try (Transaction tx = Transaction.openRoot()) {
            new RootCommitJournal(() -> ran[0]++).updateSnapshots(tx);
        }
        check("RootCommitJournal does not run on abort", ran[0] == 1);
        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction inner = Transaction.open(outer)) {
                new RootCommitJournal(() -> ran[0]++).updateSnapshots(inner);
                inner.commit();
            }
            check("RootCommitJournal waits for root", ran[0] == 1);
            outer.commit();
        }
        check("RootCommitJournal runs after root commit", ran[0] == 2);

        // 9. outer close callbacks
        List<String> events = new ArrayList<>();
        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction inner = Transaction.open(outer)) {
                inner.addOuterCloseCallback(r -> events.add("outer:" + r));
                inner.commit();
            }
            events.add("inner closed");
            outer.commit();
        }
        check("outer callback runs after outermost commit", events.equals(List.of("inner closed", "outer:COMMITTED")));
        events.clear();
        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction inner = Transaction.open(outer)) {
                inner.addOuterCloseCallback(r -> events.add("outer:" + r));
                inner.commit();
            }
        }
        check("outer callback sees ABORTED if root aborts", events.equals(List.of("outer:ABORTED")));

        // 10. bookkeeping and misuse
        check("no current transaction at rest", Transaction.getCurrentOpenedTransaction() == null);
        try (Transaction root = Transaction.openRoot()) {
            check("current transaction is the open one", Transaction.getCurrentOpenedTransaction() == root);
            check("second root while open throws", throwsISE(Transaction::openRoot));
            try (Transaction nested = Transaction.open(root)) {
                check("depths", root.depth() == 0 && nested.depth() == 1);
                check("getOpenContext", nested.getOpenContext(0) == root && nested.getOpenContext(1) == nested);
                check("closing parent while child open throws", throwsISE(root::commit));
            }
        }
        check("stack cleared after close", Transaction.getCurrentOpenedTransaction() == null);
        try (Transaction root = Transaction.openRoot()) {
            root.commit();
            check("using a closed transaction throws", throwsISE(root::commit));
        }
        try (Transaction t = Transaction.open(null)) {
            check("open(null) opens a root", t.depth() == 0);
        }

        System.out.println(failures == 0 ? "\nALL PASSED" : "\n" + failures + " FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
