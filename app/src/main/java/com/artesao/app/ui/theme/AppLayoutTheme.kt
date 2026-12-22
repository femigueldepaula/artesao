package com.artesao.app.ui.theme

enum class AppLayoutTheme(
    val id: String,
    val titulo: String,
    val tituloCurto: String,
    val descricao: String
) {
    BOTANICO_ESMERALDA(
        id = "botanico_esmeralda",
        titulo = "Botânico Esmeralda",
        tituloCurto = "Botânico\nEsmeralda",
        descricao = "Orgânico, alto contraste e leitura rápida por status"
    ),
    AMEIXA_ROSE(
        id = "ameixa_rose",
        titulo = "Ameixa & Rosé",
        tituloCurto = "Ameixa\n& Rosé",
        descricao = "Boutique, elegante e acolhedor"
    ),
    INDIGO_MINIMALISTA(
        id = "indigo_minimalista",
        titulo = "Índigo Minimalista",
        tituloCurto = "Índigo\nMinimalista",
        descricao = "Editorial, geométrico e foco numérico"
    );

    companion object {
        val PADRAO: AppLayoutTheme = AMEIXA_ROSE

        fun fromId(id: String?): AppLayoutTheme =
            entries.firstOrNull { it.id == id } ?: PADRAO
    }
}
