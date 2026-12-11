package uspace.domain.cruise.cabin;

public class Cabin {
    private final CabinId id;
    private final CabinType category;

    public Cabin(CabinId id, CabinType category) {
        this.id = id;
        this.category = category;
    }

    public CabinId getId() {
        return id;
    }

    public CabinType getCategory() {
        return category;
    }

    public boolean isOfCategory(CabinType cabinType) {
        return category == cabinType;
    }
}
