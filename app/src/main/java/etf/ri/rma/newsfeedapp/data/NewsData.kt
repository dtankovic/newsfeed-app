package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.Tag
import java.util.*

object NewsData {
    fun getAllNews(): List<NewsItem> {
        return listOf(
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "NASA otkrila novi egzoplanet sličan Zemlji",
                snippet = "NASA je potvrdila postojanje novog egzoplaneta koji se nalazi u naseljivoj zoni svoje zvijezde.",
                imageUrl = "https://ichef.bbci.co.uk/ace/standard/976/cpsprodpb/14235/production/_100058428_mediaitem100058424.jpg",
                category = "Nauka/tehnologija",
                isFeatured = true,
                source = "NASA",
                publishedDate = "2025-05-20",
                imageTags = arrayListOf(Tag("svemir"), Tag("planeta"), Tag("NASA"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Apple predstavio novi iPhone SE 2025",
                snippet = "Apple je lansirao novi iPhone SE s unaprijeđenim A18 čipom i boljom kamerom.",
                imageUrl = "https://cdn.pixabay.com/photo/2015/04/23/22/00/new-year-background-736885_1280.jpg",
                category = "Nauka/tehnologija",
                isFeatured = true,
                source = "TechCrunch",
                publishedDate = "2025-04-10",
                imageTags = arrayListOf(Tag("telefon"), Tag("apple"), Tag("iphone"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Svjetsko prvenstvo u košarci: BiH protiv Srbije",
                snippet = "Dramatična utakmica između reprezentacija BiH i Srbije na SP-u u Manili.",
                imageUrl = "https://cdn.pixabay.com/photo/2024/05/26/10/15/bird-8788491_1280.jpg",
                category = "Sport",
                isFeatured = false,
                source = "Klix",
                publishedDate = "2025-05-15",
                imageTags = arrayListOf(Tag("košarka"), Tag("reprezentacija"), Tag("utakmica"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Inflacija u BiH pala na najniži nivo u 2 godine",
                snippet = "Cijene osnovnih životnih namirnica stabilizirane su u prvom kvartalu.",
                imageUrl = "https://www.mdxblog.io/images/posts/how-to-use-images/grass-tree-sky.jpg",
                category = "Biznis",
                isFeatured = false,
                source = "BiznisInfo",
                publishedDate = "2025-03-12",
                imageTags = arrayListOf(Tag("ekonomija"), Tag("inflacija"), Tag("trgovina"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Nova istraživanja u borbi protiv dijabetesa",
                snippet = "Naučnici iz Švedske razvili su novu metodu za kontrolu šećera u krvi.",
                imageUrl = "https://static.vecteezy.com/system/resources/thumbnails/036/324/708/small/ai-generated-picture-of-a-tiger-walking-in-the-forest-photo.jpg",
                category = "Sport",
                isFeatured = false,
                source = "ScienceAlert",
                publishedDate = "2025-02-20",
                imageTags = arrayListOf(Tag("zdravlje"), Tag("dijabetes"), Tag("istraživanje"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Dodijeljene Oscari 2025: Velika noć za evropski film",
                snippet = "Francuski film 'Lumière' odnio je 5 nagrada, uključujući najbolji film.",
                imageUrl = "https://www.industrialempathy.com/img/remote/ZiClJf-1920w.jpg",
                category = "Moda",
                isFeatured = true,
                source = "BBC",
                publishedDate = "2025-03-28",
                imageTags = arrayListOf(Tag("film"), Tag("oscari"), Tag("evropa"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Putovanje vozom kroz Italiju ponovo u modi",
                snippet = "Sve više turista bira voz kao najromantičniji način putovanja.",
                imageUrl = "https://helpx.adobe.com/content/dam/help/en/photoshop/using/convert-color-image-black-white/jcr_content/main-pars/before_and_after/image-before/Landscape-Color.jpg",
                category = "Oglasi",
                isFeatured = false,
                source = "Conde Nast",
                publishedDate = "2025-04-08",
                imageTags = arrayListOf(Tag("voz"), Tag("putovanje"), Tag("italija"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "U Sarajevu otvoren prvi 100% veganski restoran",
                snippet = "Restoran 'Zelenilo' nudi samo biljnu ishranu, bez kompromisa.",
                imageUrl = "https://i0.wp.com/picjumbo.com/wp-content/uploads/beautiful-fall-nature-scenery-free-image.jpeg?w=600&quality=80",
                category = "Moda",
                isFeatured = false,
                source = "Avaz",
                publishedDate = "2025-05-01",
                imageTags = arrayListOf(Tag("vegan"), Tag("restoran"), Tag("biljna ishrana"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Novo otkriće u kvantnoj fizici",
                snippet = "Fizičari sa MIT-a dokazali postojanje 'tamne energije' u kontrolisanim uslovima.",
                imageUrl = "https://imgv3.fotor.com/images/slider-image/A-clear-image-of-a-woman-wearing-red-sharpened-by-Fotors-image-sharpener.jpg",
                category = "Politika",
                isFeatured = false,
                source = "MIT News",
                publishedDate = "2025-04-05",
                imageTags = arrayListOf(Tag("kvantna fizika"), Tag("energija"), Tag("istraživanje"))
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Zelenski u posjeti Briselu: Fokus na obnovu infrastrukture",
                snippet = "Ukrajinski predsjednik susreo se sa EU liderima u cilju dogovora o pomoći.",
                imageUrl = "https://www.wearegecko.co.uk/media/50316/mountain-3.jpg",
                category = "Politika",
                isFeatured = false,
                source = "BBC",
                publishedDate = "2025-05-22",
                imageTags = arrayListOf(Tag("zelenski"), Tag("brisel"), Tag("politika"))
            )
        )
    }
}