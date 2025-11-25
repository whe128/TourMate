package queryProcessor;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * store all AndExp, different AndExp with the or logic
 */
public class SelectEXP {
    private final List<AndExp> andExpList = new ArrayList<>();

    public List<AndExp> getAndExpList() {
        return andExpList;
    }

    @Override
    @NotNull
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < andExpList.size(); i++) {
            if(i!=0){
                stringBuilder.append(" or ");
            }
            stringBuilder.append(andExpList.get(i).toString());
        }
        return stringBuilder.toString();
    }
}
