package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "table-texture",
        "Life counter: wood, felt, parchment or stone player cards",
        "1) Open the life counter › its menu › Settings › Player cards › Table texture: pick Wood. Every player card keeps its colour but gets wood planks running through it; Felt, Parchment and Stone the same with their own grain. Off puts the plain colours back. " +
            "2) Try it with 2, 4 and 6 players and different layouts: the texture fills each card without stretching, tall or wide. " +
            "3) Check every number, name, counter and the + / − hints still read easily on each colour, including yellow and white cards. " +
            "4) Give one player their own picture (swipe down on their card): that card shows the picture, not the texture. " +
            "5) Close and reopen the app: the texture you picked is still on."
    ),
    TesterNote(
        "empty-art",
        "Empty lists have pictures",
        "In the dark theme, every \"nothing here yet\" message now shows a small painted picture instead of the grey icon, in the same candle-lit style as the welcome banner. Look at as many as you can — the picture should fit what the screen says, sit softly on the background with no hard square edge, and the text and buttons under it should read as before: " +
            "Collection › Cards with no cards (an empty binder) · Binders tab with no binders (binder) · No binder when everything is sorted (a neat card stack) · Wishlist empty (a wish-list scroll) and while it loads (an hourglass) · Places with none (a wooden box) · Lending: nothing lent / nothing borrowed (a card tied with a ribbon) · Graded cards (a card in a case) · Collection value with no history (coins and scales) · New sets with nothing out (a wrapped parcel) and a set's \"nothing wanted\" list (scroll) · " +
            "Decks with no decks (an empty deck box) · Events with none (a trophy) · Messages with none (a sealed letter) · Friends' activity with nothing yet (a notice board) · Playgroup with no games yet (dice) · " +
            "any search or filter that matches nothing (a magnifying glass) · airplane mode on New sets or card search (an unlit lantern). " +
            "Switch to the light theme: the grey icons come back, as before."
    ),
    TesterNote(
        "welcome-banner",
        "The welcome screen has artwork",
        "1) Settings › Getting started opens the welcome screen. In the dark theme a candle-lit game table now runs across the top and fades into the background; the progress dots and Skip sit over its top, \"Welcome to Manabind\" and the title start where it has faded. Check everything reads easily. " +
            "2) Step through all four steps (Next / Later / Back): the picture stays at the top of each. Scroll a long step: the picture scrolls away with the page. " +
            "3) Switch the accent colour (gold, sapphire, amethyst, ruby, emerald) in Settings and look again: the picture should suit each one. " +
            "4) Switch to the light theme: the welcome screen has no picture there, as before. " +
            "5) Turn the phone sideways or try a tablet if you have one: the picture fills the width without stretching."
    )
)
