public class BuilderDemo {

    static final class Pizza {
        private final String size;
        private final boolean cheese, pepperoni, mushroom;

        private Pizza(Builder b) {
            this.size = b.size;
            this.cheese = b.cheese;
            this.pepperoni = b.pepperoni;
            this.mushroom = b.mushroom;
        }

        static class Builder {
            private final String size;              // required
            private boolean cheese, pepperoni, mushroom;   // optional

            Builder(String size) { this.size = size; }
            Builder cheese()    { this.cheese = true; return this; }     // return this => chainable
            Builder pepperoni() { this.pepperoni = true; return this; }
            Builder mushroom()  { this.mushroom = true; return this; }

            Pizza build() {
                if (size == null) throw new IllegalStateException("size is required");
                return new Pizza(this);
            }
        }

        public String toString() {
            return size + " pizza" + (cheese ? " +cheese" : "") +
                   (pepperoni ? " +pepperoni" : "") + (mushroom ? " +mushroom" : "");
        }
    }

    public static void main(String[] args) {
        Pizza p = new Pizza.Builder("Large").cheese().mushroom().build();
        System.out.println(p);
        System.out.println(new Pizza.Builder("Medium").pepperoni().build());
    }
}
