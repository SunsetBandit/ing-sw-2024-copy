package main.java.server.model.cardOld;

public enum Item {
    EMPTY(0),
    MUSHROOM(1),
    INSECT(2),
    PLANT(3),
    ANIMAL(4),
    QUILL(5),
    INKWELL(6),
    MANUSCRIPT(7),
    BLOCKED(8);
    private final int value;

    Item(int value) {
        this.value = value;
    }
    private int value(){return this.value;}

    //returns Item given its value (0 to 8)
    public static Item getByValue(int v){
        for(Item i: values()){
            if(i.value()==v){
                return i;
            }
        }
        return null;
    }
}
