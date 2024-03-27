package main.java.model.card;
public enum Objective {
    TwoObjects(0),
    ThreeObjects(1),
    Diagonal(2),
    LetterL(3);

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
