/** A train together with how many seats are still free on a chosen date. */
public record Availability(Train train, int seatsLeft) {

    public boolean isFull() { return seatsLeft <= 0; }

    @Override
    public String toString() {
        return train.number() + " " + train.name() + " - " + seatsLeft + " seat(s) left";
    }
}
