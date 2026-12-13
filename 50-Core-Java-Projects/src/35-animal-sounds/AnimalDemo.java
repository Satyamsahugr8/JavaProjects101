interface Animal {
    String name();
    String sound();
    default String describe() {          // a shared default, right in the interface
        return name() + " says " + sound();
    }
}

class Dog implements Animal {
    public String name() { return "Dog"; }
    public String sound() { return "Woof"; }
}

class Cat implements Animal {
    public String name() { return "Cat"; }
    public String sound() { return "Meow"; }
}

class Cow implements Animal {
    public String name() { return "Cow"; }
    public String sound() { return "Moo"; }
}

public class AnimalDemo {
    public static void main(String[] args) {
        Animal[] animals = { new Dog(), new Cat(), new Cow() };
        for (Animal a : animals) System.out.println(a.describe());
    }
}
