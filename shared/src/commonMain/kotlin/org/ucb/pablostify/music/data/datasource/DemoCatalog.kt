package org.ucb.pablostify.music.data.datasource
import org.ucb.pablostify.music.domain.model.Track

object DemoCatalog {
    // The user supplied Moscow Mule for a local playback demo; other mockup tracks use the original demo loop.
    val tracks = listOf(
        Track("local-moscow-mule", "Moscow Mule", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Reggaetón / synthwave", 252, "asset://moscow_mule.m4a"),
        Track("demo-1", "Kwaku the Traveller", "Black Sherif", "The Villain I Never Was", "kwaku", "Afrobeats", favorite = true),
        Track("demo-2", "Silence", "Marshmello, Khalid", "Silence", "silence", "Electronic", favorite = true),
        Track("demo-3", "7 Minutes", "Dean Lewis", "A Place We Knew", "dean", "Pop", favorite = true),
        Track("demo-4", "Pretty Girl", "Maggie Lindemann", "Cheat Codes × CADE Remix", "pretty", "Pop", favorite = true),
        Track("demo-5", "Let Her Go", "Passenger", "All the Little Lights", "passenger", "Indie", favorite = true),
        Track("demo-6", "Hurtless (Acoustic)", "Dean Lewis", "Hurtless", "hurtless", "Acoustic"),
        Track("demo-7", "Believer", "Imagine Dragons", "Evolve", "evolve", "Rock"),
        Track("demo-8", "Chandelier", "Sia", "1000 Forms of Fear", "sia", "Pop"),
    )
}
