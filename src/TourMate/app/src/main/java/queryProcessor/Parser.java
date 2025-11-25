package queryProcessor;

/**
 * A parser for processing search expressions defined by a specific grammar.
 * The supported grammar is as follows:
 * <p>
 * <SEARCH_EXP> :: <SELECT_EXP> | <SELECT_EXP> + <NOT> + <FILTER_EXP> | <NOT> + <FILTER_EXP>
 * <SELECT_EXP> :: <AND_EXP> | <AND_EXP> + <OR> + <SELECT_EXP>
 * <AND_EXP> :: <MUL_WORD> / <MUL_WORD> + <AND> + <AND_EXP>
 * <FILTER_EXP> :: <WORD> / <WORD> + <FILTER_EXP>
 * <MUL_WORD> ::= <WORD> | <WORD> + <WHITE_SPACE> + <MUL_WORD>
 * <p>
 * type
 * SEARCH_EXP: SearchExp (store SelectExp, FilterExp;)
 * SELECT_EXP: SelectExp (store List<AndExp>)
 * FILTER_EXP: FilterExp (store List<String)
 * AND_EXP: AndExp (store List<String>)
 * WORD: String
 * MUL_WORD: String
 */
public class Parser {

    //tokenizer
    Tokenizer tokenizer;

    /**
     * Exception thrown for illegal production formats in the parsing process.
     */
    public static class IllegalProductionException extends IllegalArgumentException {
        public IllegalProductionException(String errorMessage) {
            super(errorMessage);
        }
    }

    /**
     * Constructs a Parser with the specified tokenizer.
     *
     * @param tokenizer the tokenizer to be used for parsing
     */
    public Parser(Tokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    /**
     * Parses a search expression from the input tokens.
     * <SEARCH_EXP> ::= <SELECT_EXP> | <SELECT_EXP> + <NOT> + <FILTER_EXP> | <NOT> + <FILTER_EXP>
     *
     * @return a SearchExp object representing the parsed search expression
     * @throws IllegalProductionException if the format of the search expression is invalid
     */
    public SearchExp parserSearchExp(){
        //empty just give the empty list
        if(!tokenizer.hasNext()){
            return new SearchExp();
        }

        //start with not, just do the filter
        if(tokenizer.currentToken().getType() == Token.TokenType.NOT){
            //skip the not
            tokenizer.next();
            return new SearchExp(new SelectEXP(), parserFilterExp());
        }

        SelectEXP selectEXP = parserSelectExp();
        //filter first is empty
        FilterExp filterExp = new FilterExp();

        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            //after parse the select, the filter part must start with not
            if(nextToken.getType() != Token.TokenType.NOT){
                throw new IllegalProductionException("error format: after the SELECT_EXP, must follow NOT");
            }
            //skip the not
            tokenizer.next();
            //if it has not key word, and use the parser filterExp
            filterExp = parserFilterExp();
        }
        return new SearchExp(selectEXP,filterExp);
    }

    /**
     * Parses a select expression from the input tokens.
     * <SELECT_EXP> :: <AND_EXP> | <AND_EXP> + <OR> + <SELECT_EXP>
     *
     * @return a SelectEXP object representing the parsed select expression
     * @throws IllegalProductionException if the format of the select expression is invalid
     */
    private SelectEXP parserSelectExp(){
        SelectEXP selectEXP = new SelectEXP();
        AndExp andExp = parserAndExp();
        selectEXP.getAndExpList().add(andExp);

        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            if(nextToken.getType() == Token.TokenType.OR){
                //skip or
                tokenizer.next();
                //parser recursively
                selectEXP.getAndExpList().addAll(parserSelectExp().getAndExpList());
            } else if(nextToken.getType() == Token.TokenType.WORD){
                //and exp cannot follow word
                throw new IllegalProductionException("error format: AND_EXP cannot follow the WORD");
            } else if(nextToken.getType() == Token.TokenType.AND){
                //and can only in the -and exp
                throw new IllegalProductionException("error format: AND_EXP cannot follow the AND");
            } else if(nextToken.getType() == Token.TokenType.NOT){
                //finish the select
            }
        }
        return selectEXP;
    }

    /**
     * Parses a filter expression from the input tokens.
     * <FILTER_EXP> :: <WORD> / <WORD> + <FILTER_EXP>
     *
     * @return a FilterExp object representing the parsed filter expression
     * @throws IllegalProductionException if the format of the select expression is invalid
     */
    private FilterExp parserFilterExp(){

        FilterExp filterExp = new FilterExp();
        String word = parserWord();
        filterExp.getFilterList().add(word);
        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            if(nextToken.getType() == Token.TokenType.WORD){
                filterExp.getFilterList().addAll(parserFilterExp().getFilterList());
            } else {
                //can only word in the filter exp
                throw new IllegalProductionException("error format: in FILTER_EXP can only follow the WORD");
            }
        }
        return filterExp;
    }

    /**
     * Parses an And expression from the input tokens.
     * <AND_EXP> :: <MUL_WORD> / <MUL_WORD> + <AND> + <AND_EXP>
     *
     * @return an AndExp object representing the parsed AND expression
     * @throws IllegalProductionException if the format of the AND expression is invalid
     */
    private AndExp parserAndExp(){
        AndExp andExp = new AndExp();
        String multiWord = parserMultiWord();
        andExp.getAndStringList().add(multiWord);
        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            if(nextToken.getType() == Token.TokenType.AND){
                //skip and
                tokenizer.next();
                andExp.getAndStringList().addAll(parserAndExp().getAndStringList());
            }
        }
        return andExp;
    }

    /**
     * Parses multiple words from the input tokens.
     * <MUL_WORD> ::= <WORD> | <WORD> + <WHITE_SPACE> + <MUL_WORD>
     *
     * @return a string representing the concatenated words
     * @throws IllegalProductionException if the format of the multiple words is invalid
     */
    private String parserMultiWord(){
        String multiWord = parserWord();

        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            if(nextToken.getType() == Token.TokenType.WORD){
                multiWord = multiWord + " "+ parserMultiWord();
            }
        }
        return multiWord;
    }

    /**
     * Parses a single word from the input tokens.
     *
     * @return the parsed word as a string
     * @throws IllegalProductionException if the token is not a word or if no tokens are available
     */
    private String parserWord(){
        if(tokenizer.hasNext()){
            Token nextToken = tokenizer.currentToken();
            if(nextToken.getType() != Token.TokenType.WORD){
                throw new IllegalProductionException("error format: parser word but the token is not word");
            }
            String word = nextToken.getValue();
            tokenizer.next();
            return word;
        } else {
            throw new IllegalProductionException("error format: no word for parser");
        }
    }
}
