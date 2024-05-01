package main.java.server.model.cardOld;

public enum Objective {
    TWO_OBJECTS(0),
    THREE_OBJECTS(1),
    DIAGONAL(2),
    LETTER_L(3);

    private int value;
    Objective(int value){
        this.value=value;
    }
    private int value(){return this.value;}


    //returns Objective given its value (0 to 4)
    public static Objective getByValue(int v){
        for(Objective o: values()){
            if(o.value()==v){
                return o;
            }
        }
        return null;
    }

}
