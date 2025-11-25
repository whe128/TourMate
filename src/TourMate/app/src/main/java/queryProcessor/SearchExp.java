package queryProcessor;

import org.jetbrains.annotations.NotNull;

/**
 * use the searchExp to store the selectExp and filterExp
 * this two sub exp is used to select and filter
 */
public class SearchExp {
    private final SelectEXP selectExp;
    private final FilterExp filterExp;

    public SearchExp() {
        this.selectExp = new SelectEXP();
        this.filterExp = new FilterExp();
    }

    public SearchExp(SelectEXP selectExp, FilterExp filterExp) {
        this.selectExp = selectExp;
        this.filterExp = filterExp;
    }

    public FilterExp getFilterExp() {
        return filterExp;
    }

    public SelectEXP getSelectExp() {
        return selectExp;
    }

    @Override
    @NotNull
    public String toString() {
        return "{ " + selectExp.toString() + " } Not " + filterExp.toString();
    }
}
