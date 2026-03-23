import java.util.Random;
import java.util.*;

public class BlackJack {
    //initialise deck, player and dealer variables
    public String[] deck;
    public String[] suits = {"C", "S", "H", "D"};
    public String[] ranks = {"2", "3", "4", "5", "6" , "7", "8", "9", "10", "J", "Q", "K", "A"};
    public int cardIndex = 0;
    public int playerIndex = 0;
    public int dealerIndex = 0;
    public String[] player;
    public String[] dealer;

    // lots of boolean flags to keep everything under control
    public boolean busted = false;
    public boolean standing = false;
    public boolean blackjack = false;
    public boolean dealerBusted = false;
    public boolean dealerBlackjack = false;
    public boolean conclude = false;
    public boolean playerWin = false;
    public boolean dealerWin = false;
    public boolean draw = false;


    // combines ranks and suits to build 52 card deck
    public void buildDeck() {
        deck = new String[52];
        int index = 0;
        for (String suit : suits) {
            for (String rank : ranks) {
                deck[index] = rank + suit;
                index++;
            }
        }
    }

    // assigns values to each rank ranks in the deck by converting the first part of the string into an int
    public static int getValues(String card) {
        String rank = card.substring(0, card.length() - 1);

        return switch (rank) {
            case "A" -> 11;
            case "K", "Q", "J", "10" -> 10;
            default -> Integer.parseInt(rank);
        };
    }

    //simple fischer-yates deck shuffle loop
    public void shuffleDeck() {
        Random rand = new Random();
        for (int i = deck.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            String temp = deck[i];
            deck[i] = deck[j];
            deck[j] = temp;
        }
    }

    // deals a card based off of current deck position (index)
    public String dealCard() {
        return deck[cardIndex++];
    }

    // dealer and player are given 2 cards each, black jack logic for both players and a log call at the end
    public void startRound() {
        dealer = new String[10];
        player = new String[10];
        dealer[dealerIndex++] = dealCard();
        player[playerIndex++] = dealCard();
        dealer[dealerIndex++] = dealCard();
        player[playerIndex++] = dealCard();

        if (getHandValue(player, playerIndex) == 21) {
            blackjack = true;
        }
        if (getHandValue(dealer, dealerIndex) == 21) {
            dealerBlackjack = true;
        }
        Log();
    }

    //player is given the choice to hit or stand if it is possible to do so, bust logic is used if score is over 21
    public void playerTurn() {
        Scanner input = new Scanner(System.in);

        while (!busted && !standing && !blackjack && !dealerBlackjack) {
            System.out.println("What would you like to do:");
            System.out.println("Hit (1), or stand (0) ?");
            int choice = input.nextInt();
            if (choice == 0) {
                System.out.println("Player stands");
                standing = true;
                return;
            }

            if (choice == 1) {
                System.out.println("Player hits");
                player[playerIndex++] = dealCard();
            }
            if (getHandValue(player, playerIndex) > 21) {
                busted = true;
                Log();
                return;
            }
            Log();
        }
    }

    // dealer automatically draws up to 16, does nothing if he has a blackjack, the user has a black jack, or the user is busted
    public void dealerTurn() {
        if (busted || blackjack || dealerBlackjack) return;
        int score = getHandValue(dealer, dealerIndex);
        while (score < 17)
        {
            dealer[dealerIndex++] = dealCard();
            score = getHandValue(dealer, dealerIndex);
        }

        if (score > 21) dealerBusted = true;
    }

    // logic once all turns are complete, adds up scores and decides a winner. 'Conclude' boolean is swapped to true, this is for the log
    public void Conclude() {
        int playerScore = getHandValue(player, playerIndex);
        int dealerScore = getHandValue(dealer, dealerIndex);

        if (blackjack && dealerBlackjack) draw = true;
        else if (blackjack) playerWin = true;
        else if (dealerBlackjack) dealerWin = true;
        else if (busted) dealerWin = true;
        else if (dealerBusted) playerWin = true;
        else if (playerScore > dealerScore) playerWin = true;
        else if (dealerScore > playerScore) dealerWin = true;
        else draw = true;

        conclude = true;
        Log();
    }

    // reads in the values of each card in hand and addss them up. Handles aces being 11 or 1
    public int getHandValue(String[] hand, int handSize) {
        int total = 0;
        int aces = 0;

        for (int i = 0; i < handSize; i++) {
            int value = getValues(hand[i]);
            total = value + total;
            if (hand[i].startsWith("A")) aces++;
        }

        while (total > 21 && aces > 0) {
            total = total - 10;
            aces--;
        }

        return total;
    }
   
    //UI Log. Uses helper functions to display information
    public void Log() {
        if(!conclude && !blackjack && !dealerBlackjack) {
            System.out.println("Dealer's cards:");
            if (!busted && !standing) cardDisplayDealer();
            else cardDisplay(dealer, dealerIndex);
            System.out.println("Players's cards:");
            cardDisplay(player, playerIndex);
        }

        if (conclude)
        {
            System.out.println("Dealer's cards:");
            if (blackjack && !dealerBlackjack) cardDisplayDealer();
            else cardDisplay(dealer, dealerIndex);
            System.out.println("Players's cards:");
            cardDisplay(player, playerIndex);
            if (busted) System.out.println("You went bust!");
            if (blackjack) System.out.println("Player got blackjack!");
            if (dealerWin) System.out.println("Dealer wins!");
            else if (playerWin) System.out.println("Player wins!");
            else System.out.println("Push!");
        }

    }

    // Log helper, displays passed in users information
    public void cardDisplay(String[] user, int handSize)  {
        int i;
        for (i = 0; i < handSize; i++) {
            System.out.print(user[i]);
            if (i < handSize - 1) System.out.print(", ");
            if (i == handSize - 1) System.out.println();
        }
        System.out.println("Total = " + getHandValue(user, handSize));
    }


    // log helper just for the dealer while cards or hidden. Hard coded for the dealer as other usage is not needed.
    public void cardDisplayDealer()  {
        System.out.print(dealer[0]);
        System.out.print(" ?" + '\n');
        System.out.println("Total = " + getHandValue(dealer, 1) + " + ?");
    }

     void main() {
        BlackJack game = new BlackJack();
        game.buildDeck();
        game.shuffleDeck();
        game.startRound();
        game.playerTurn();
        game.dealerTurn();
        game.Conclude();
    }
}
