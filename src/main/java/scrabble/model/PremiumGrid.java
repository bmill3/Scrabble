package scrabble.model;

public final class PremiumGrid implements Premiums {
    public final int N;
    public final WordMultiplier[][] W;
    public final LetterMultiplier[][] L;

    public PremiumGrid(int N){ this.N=N; this.W=new WordMultiplier[N][N]; this.L=new LetterMultiplier[N][N]; }

    @Override
    public int N(){ return N; }

    @Override
    public WordMultiplier word(int r,int c){ return W[r][c]; }

    @Override
    public LetterMultiplier letter(int r,int c){ return L[r][c]; }
}
