package main.java.server.model.cardOld;

public enum Reward {
    SIMPLE(0),
    CORNERS(1),
    QUILL(2),
    INKWELL(3),
    MANUSCRIPT(4);

    private final int value;
    Reward(int value){
        this.value=value;
    }
    private int value(){return this.value;}


    //returns Reward given its value (0 to 4)
    public static Reward getByValue(int v){
        for(Reward r: values()){
            if(r.value()==v){
                return r;
            }
        }
        return null;
    }

    public static Item convertToItem(Reward reward){
        Item item = null;
        if((reward != Reward.SIMPLE) || (reward != Reward.CORNERS)){
            item = Item.values()[reward.ordinal()+3];
        }
        return item;
    }
}
