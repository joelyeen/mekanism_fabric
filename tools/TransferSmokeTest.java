import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandlerUtil;
import io.github.joelyeen.mekanismfabric.compat.transfer.resource.Resource;
import io.github.joelyeen.mekanismfabric.compat.transfer.resource.ResourceStack;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.Arrays;

/** Plain-Java smoke test for the generic transfer layer (no Minecraft needed). */
public class TransferSmokeTest {

    static int failures;

    record Str(String name) implements Resource {
        static final Str EMPTY = new Str("");

        @Override
        public boolean isEmpty() {
            return name.isEmpty();
        }
    }

    /** Fixed-capacity slots, all state journaled. */
    static class Slots extends SnapshotJournal<Object[]> implements ResourceHandler<Str> {
        final Str[] types;
        final int[] amounts;
        final int capacity;

        Slots(int size, int capacity) {
            this.types = new Str[size];
            this.amounts = new int[size];
            this.capacity = capacity;
            Arrays.fill(types, Str.EMPTY);
        }

        @Override
        protected Object[] createSnapshot() {
            return new Object[]{types.clone(), amounts.clone()};
        }

        @Override
        protected void revertToSnapshot(Object[] snapshot) {
            System.arraycopy((Str[]) snapshot[0], 0, types, 0, types.length);
            System.arraycopy((int[]) snapshot[1], 0, amounts, 0, amounts.length);
        }

        @Override
        public int size() {
            return types.length;
        }

        @Override
        public Str getResource(int index) {
            return types[index];
        }

        @Override
        public long getAmountAsLong(int index) {
            return amounts[index];
        }

        @Override
        public long getCapacityAsLong(int index, Str resource) {
            return capacity;
        }

        @Override
        public boolean isValid(int index, Str resource) {
            return true;
        }

        @Override
        public int insert(int index, Str resource, int amount, TransactionContext tx) {
            if (!types[index].isEmpty() && !types[index].equals(resource)) {
                return 0;
            }
            int accepted = Math.min(amount, capacity - amounts[index]);
            if (accepted > 0) {
                updateSnapshots(tx);
                types[index] = resource;
                amounts[index] += accepted;
            }
            return accepted;
        }

        @Override
        public int extract(int index, Str resource, int amount, TransactionContext tx) {
            if (!types[index].equals(resource)) {
                return 0;
            }
            int taken = Math.min(amount, amounts[index]);
            if (taken > 0) {
                updateSnapshots(tx);
                amounts[index] -= taken;
                if (amounts[index] == 0) {
                    types[index] = Str.EMPTY;
                }
            }
            return taken;
        }
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }

    static boolean throwsIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Str a = new Str("a"), b = new Str("b");

        // basic insert, commit and abort
        Slots s = new Slots(3, 10);
        try (Transaction tx = Transaction.openRoot()) {
            check("insert spreads across indices (default)", s.insert(a, 25, tx) == 25 && Arrays.equals(s.amounts, new int[]{10, 10, 5}));
        }
        check("abort reverts the whole insert", ResourceHandlerUtil.isEmpty(s));
        try (Transaction tx = Transaction.openRoot()) {
            s.insert(a, 25, tx);
            tx.commit();
        }
        check("commit keeps it", Arrays.equals(s.amounts, new int[]{10, 10, 5}));
        check("insert beyond capacity is capped", insertRoot(s, a, 100) == 5);
        check("a different resource has no room", insertRoot(s, b, 1) == 0);
        check("isFull when every slot is full", ResourceHandlerUtil.isFull(s));
        check("contains", ResourceHandlerUtil.contains(s, a) && !ResourceHandlerUtil.contains(s, b));
        check("default extract spans indices", extractRoot(s, a, 12) == 12 && Arrays.equals(s.amounts, new int[]{0, 8, 10}));
        check("emptied slot is cleared", s.types[0].isEmpty());
        check("not full anymore", !ResourceHandlerUtil.isFull(s));

        // preconditions
        try (Transaction tx = Transaction.openRoot()) {
            check("empty resource rejected", throwsIAE(() -> s.insert(Str.EMPTY, 1, tx)));
            check("negative amount rejected", throwsIAE(() -> s.insert(a, -1, tx)));
        }

        // insertStacking prefers matching slots over empty ones
        Slots t = new Slots(3, 10);
        try (Transaction tx = Transaction.openRoot()) {
            t.insert(2, a, 4, tx);
            tx.commit();
        }
        int ins = ResourceHandlerUtil.insertStacking(t, a, 8, null);
        check("insertStacking fills the existing stack first", ins == 8 && Arrays.equals(t.amounts, new int[]{2, 0, 10}));

        // null transaction means commit
        check("null transaction commits", t.amounts[2] == 10);

        // findExtractableResource does not change anything
        Slots u = new Slots(2, 10);
        insertRoot(u, b, 3);
        Str found = ResourceHandlerUtil.findExtractableResource(u, r -> r.name().equals("b"), null);
        check("findExtractableResource finds it without extracting", b.equals(found) && u.amounts[0] == 3);
        check("filter respected", ResourceHandlerUtil.findExtractableResource(u, r -> r.name().equals("a"), null) == null);

        // extractFirst
        ResourceStack<Str> got = ResourceHandlerUtil.extractFirst(u, r -> true, 2, null);
        check("extractFirst returns stack and commits", got != null && got.amount() == 2 && u.amounts[0] == 1);
        check("extractFirst returns null when nothing matches", ResourceHandlerUtil.extractFirst(u, r -> r.name().equals("zzz"), 5, null) == null);

        // moveFirst
        Slots src = new Slots(2, 10), dst = new Slots(1, 4);
        insertRoot(src, a, 9);
        ResourceStack<Str> moved = ResourceHandlerUtil.moveFirst(src, dst, r -> true, 100, null);
        check("moveFirst moves only what the destination accepts", moved != null && moved.amount() == 4 && src.amounts[0] == 5 && dst.amounts[0] == 4);
        check("moveFirst returns null when destination is full", ResourceHandlerUtil.moveFirst(src, dst, r -> true, 100, null) == null && src.amounts[0] == 5);

        // moveFirst inside an outer transaction that aborts
        Slots src2 = new Slots(1, 10), dst2 = new Slots(1, 10);
        insertRoot(src2, a, 6);
        try (Transaction outer = Transaction.openRoot()) {
            ResourceStack<Str> m = ResourceHandlerUtil.moveFirst(src2, dst2, r -> true, 6, outer);
            check("moveFirst visible inside outer", m != null && dst2.amounts[0] == 6 && src2.amounts[0] == 0);
        }
        check("outer abort undoes the move", src2.amounts[0] == 6 && dst2.amounts[0] == 0);

        // amount helpers
        check("getAmountAsInt / getCapacityAsInt", s.getAmountAsInt(1) == 8 && s.getCapacityAsInt(0, a) == 10);
        check("isEmpty on fresh handler", ResourceHandlerUtil.isEmpty(new Slots(2, 5)));
        check("ResourceStack rejects negative", throwsIAE(() -> ResourceStack.create(a, -1)));
        check("ResourceStack empty detection", ResourceStack.create(a, 0).isEmpty() && ResourceStack.create(Str.EMPTY, 3).isEmpty());

        System.out.println(failures == 0 ? "\nALL PASSED" : "\n" + failures + " FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }

    static int insertRoot(Slots s, Str r, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int n = s.insert(r, amount, tx);
            tx.commit();
            return n;
        }
    }

    static int extractRoot(Slots s, Str r, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int n = s.extract(r, amount, tx);
            tx.commit();
            return n;
        }
    }
}
