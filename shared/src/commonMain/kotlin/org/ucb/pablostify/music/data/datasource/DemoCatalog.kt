package org.ucb.pablostify.music.data.datasource

import org.ucb.pablostify.music.domain.model.Track

object DemoCatalog {
    // Local files and tags supplied by the user; all tracks belong to Un Verano Sin Ti (2022).
    // Order follows the album; three tracks between Tarot and Ojitos Lindos were not supplied.
    val tracks = listOf(
        Track("local-moscow-mule", "Moscow Mule", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 246, "asset://moscow_mule.mp3"),
        Track("local-despues-de-la-playa", "Después de la Playa", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 230, "asset://despues_de_la_playa.mp3"),
        Track("local-me-porto-bonito", "Me Porto Bonito", "Bad Bunny, Chencho Corleone", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 178, "asset://me_porto_bonito.mp3"),
        Track("local-titi-me-pregunto", "Tití Me Preguntó", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 243, "asset://titi_me_pregunto.mp3"),
        Track("local-un-ratito", "Un Ratito", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 177, "asset://un_ratito.mp3"),
        Track("local-yo-no-soy-celoso", "Yo No Soy Celoso", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 230, "asset://yo_no_soy_celoso.mp3"),
        Track("local-tarot", "Tarot", "Bad Bunny, JHAYCO", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 238, "asset://tarot.mp3"),
        Track("local-ojitos-lindos", "Ojitos Lindos", "Bad Bunny, Bomba Estéreo", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 258, "asset://ojitos_lindos.mp3"),
        Track("local-el-apagon", "El Apagón", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 201, "asset://el_apagon.mp3"),
        Track("local-otro-atardecer", "Otro Atardecer", "Bad Bunny, The Marías", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 244, "asset://otro_atardecer.mp3"),
        Track("local-un-coco", "Un Coco", "Bad Bunny", "Un Verano Sin Ti", "un_verano_sin_ti", "Latin", 196, "asset://un_coco.mp3"),
    )
}
