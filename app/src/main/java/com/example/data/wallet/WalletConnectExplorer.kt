package com.example.data.wallet

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WcExplorerWallet(
    val id: String,
    val name: String,
    val imageUrl: String,
    val nativeScheme: String,
    val universalUrl: String,
    val homepage: String,
    val accentColor: Color,
    val isCertified: Boolean = true
)

object WalletConnectExplorer {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val bitmapCache = LruCache<String, ImageBitmap>(140)

    fun logoUrlForImageId(imageId: String, projectId: String): String {
        if (imageId.isBlank()) return ""
        return "https://explorer-api.walletconnect.com/v3/logo/md/$imageId?projectId=$projectId"
    }

    fun curatedWallets(projectId: String): List<WcExplorerWallet> = listOf(
        WcExplorerWallet(
            id = "c57ca95b47569778a828d19178114f4db188b89b763c899ba0be274e97267d96",
            name = "MetaMask",
            imageUrl = logoUrlForImageId("eebe4a7f-7166-402f-92e0-1f64ca2aa800", projectId),
            nativeScheme = "metamask://",
            universalUrl = "https://metamask.app.link",
            homepage = "https://metamask.io",
            accentColor = Color(0xFFF6851B)
        ),
        WcExplorerWallet(
            id = "4622a2b2d6af1c9844944291e5e7351a6aa24cd7b23099efac1b2fd875da31a0",
            name = "Trust Wallet",
            imageUrl = logoUrlForImageId("7677b54f-3486-46e2-4e37-bf8747814f00", projectId),
            nativeScheme = "trust://",
            universalUrl = "https://link.trustwallet.com",
            homepage = "https://trustwallet.com",
            accentColor = Color(0xFF3375BB)
        ),
        WcExplorerWallet(
            id = "8a0ee50d1f22f6651afcae7eb4253e52a3310b90af5daef78a8c4929a9bb99d4",
            name = "Binance Wallet",
            imageUrl = logoUrlForImageId("ebac7b39-688c-41e3-7912-a4fefba74600", projectId),
            nativeScheme = "bnc://app.binance.com/cedefi",
            universalUrl = "https://app.binance.com/cedefi",
            homepage = "https://www.binance.com/en/web3wallet",
            accentColor = Color(0xFFF0B90B)
        ),
        WcExplorerWallet(
            id = "0b415a746fb9ee99cce155c2ceca0c6f6061b1dbca2d722b3ba16381d0562150",
            name = "SafePal",
            imageUrl = logoUrlForImageId("252753e7-b783-4e03-7f77-d39864530900", projectId),
            nativeScheme = "safepalwallet://",
            universalUrl = "https://link.safepal.io",
            homepage = "https://www.safepal.com",
            accentColor = Color(0xFF6366F1)
        ),
        WcExplorerWallet(
            id = "20459438007b75f4f4acb98bf29aa3b800550309646d375da5fd4aac6c2a2c66",
            name = "TokenPocket",
            imageUrl = logoUrlForImageId("f323633c-b271-489a-1760-4f7a64f06f00", projectId),
            nativeScheme = "tpoutside://",
            universalUrl = "",
            homepage = "https://www.tokenpocket.pro",
            accentColor = Color(0xFF2980FE)
        ),
        WcExplorerWallet(
            id = "971e689d0a5be527bac79629b4ee9b925e82208e5168b733496a09c0faed0709",
            name = "OKX Wallet",
            imageUrl = logoUrlForImageId("45f2f08e-fc0c-4d62-3e63-404e72170500", projectId),
            nativeScheme = "okx://wallet",
            universalUrl = "https://www.okx.com/download",
            homepage = "https://www.okx.com/web3",
            accentColor = Color(0xFFFFFFFF)
        ),
        WcExplorerWallet(
            id = "38f5d18bd8522c244bdd70cb4a68e0e718865155811c043f052fb9f1c51de662",
            name = "Bitget Wallet",
            imageUrl = logoUrlForImageId("2f604e05-97ea-40d9-4313-fc8c9c210e00", projectId),
            nativeScheme = "bitkeep://",
            universalUrl = "https://bkcode.vip",
            homepage = "https://web3.bitget.com",
            accentColor = Color(0xFF00F0FF)
        ),
        WcExplorerWallet(
            id = "fd20dc426fb37566d803205b19bbc1d4096b248ac04548e3cfb6b3a38bd033aa",
            name = "Coinbase Wallet",
            imageUrl = logoUrlForImageId("a5ebc364-8f91-4200-fcc6-be81310a0000", projectId),
            nativeScheme = "cbwallet://",
            universalUrl = "https://go.cb-w.com",
            homepage = "https://www.coinbase.com/wallet",
            accentColor = Color(0xFF0052FF)
        ),
        WcExplorerWallet(
            id = "c03dfee351b6fcc421b4494ea33b9d4b92a984f87aa76d1663bb28705e95034a",
            name = "Uniswap Wallet",
            imageUrl = logoUrlForImageId("9f7e1c2f-3b87-4b65-c2e6-8d4776ef3b00", projectId),
            nativeScheme = "uniswap://",
            universalUrl = "https://uniswap.org/app",
            homepage = "https://wallet.uniswap.org",
            accentColor = Color(0xFFFC72FF)
        ),
        WcExplorerWallet(
            id = "1ae92b26df02f0abca6304df07debccd18262fdf5fe82daa81593582dac9a369",
            name = "Rainbow",
            imageUrl = logoUrlForImageId("7a33d2f1-31c5-4c0b-9f91-8a49c9646d00", projectId),
            nativeScheme = "rainbow://",
            universalUrl = "https://rnbwapp.com",
            homepage = "https://rainbow.me",
            accentColor = Color(0xFF38BDF8)
        ),
        WcExplorerWallet(
            id = "a797aa35c0fadbfc1a53e7f675162ed5226968b44a19ee3d24385c64d1d3c393",
            name = "Phantom",
            imageUrl = logoUrlForImageId("c38443bb-b3c1-4697-e569-408de3fcc100", projectId),
            nativeScheme = "phantom://",
            universalUrl = "https://phantom.app/ul",
            homepage = "https://phantom.app",
            accentColor = Color(0xFFAB9FF2)
        ),
        WcExplorerWallet(
            id = "19177a98252e07ddfc9af2083ba8e07ef627cb6103467ffebb3f8f4205fd7927",
            name = "Ledger Live",
            imageUrl = logoUrlForImageId("3c2f7465-8d5c-4c3c-ae7c-911dc4627300", projectId),
            nativeScheme = "ledgerlive://",
            universalUrl = "",
            homepage = "https://www.ledger.com/ledger-live",
            accentColor = Color(0xFFE5E7EB)
        ),
        WcExplorerWallet(
            id = "ecc4036f814562b41a5268adc86270ffc13bc7e7120907fe4b12a08de564b588",
            name = "Zerion",
            imageUrl = logoUrlForImageId("f216b73e-0b7a-4989-4240-6282a9a26e00", projectId),
            nativeScheme = "zerion://",
            universalUrl = "https://link.zerion.io",
            homepage = "https://zerion.io",
            accentColor = Color(0xFF3232DC)
        ),
        WcExplorerWallet(
            id = "c286eebc742a537cd1d6818363e9dc53b21759a1e8e5d9b263d0c03ec7703576",
            name = "1inch Wallet",
            imageUrl = logoUrlForImageId("e6a0efad-b802-46c3-c2d5-9f97e29a8c00", projectId),
            nativeScheme = "oneinch://",
            universalUrl = "https://wallet.1inch.io",
            homepage = "https://1inch.io/wallet",
            accentColor = Color(0xFF1F3B6E)
        ),
        WcExplorerWallet(
            id = "e9ff15be73584489ca4a66f64d32c4537711797e30b6660dbcb71ea72a42b1f4",
            name = "Exodus",
            imageUrl = logoUrlForImageId("4c16cad4-cac9-4643-6726-c696efaf5200", projectId),
            nativeScheme = "exodus://",
            universalUrl = "https://exodus.com/m",
            homepage = "https://www.exodus.com",
            accentColor = Color(0xFF8C62FF)
        ),
        WcExplorerWallet(
            id = "18388be9ac2d02726dbac9777c96efaac06d744b2f6d580fccdd4127a6d01fd1",
            name = "Rabby Wallet",
            imageUrl = logoUrlForImageId("255e6ba2-8dfd-43ad-e88e-57cbb98f6800", projectId),
            nativeScheme = "rabby://",
            universalUrl = "",
            homepage = "https://rabby.io",
            accentColor = Color(0xFF7084FF)
        ),
        WcExplorerWallet(
            id = "f2436c67184f158d1beda5df53298ee84abfc367581e4505134b5bcf5f46697d",
            name = "Crypto.com Onchain",
            imageUrl = logoUrlForImageId("7c5ff577-a68d-49c5-02cd-3d83637b0b00", projectId),
            nativeScheme = "dfw://",
            universalUrl = "https://wallet.crypto.com",
            homepage = "https://crypto.com/onchain",
            accentColor = Color(0xFF1199FA)
        ),
        WcExplorerWallet(
            id = "5864e2ced7c293e9803d61e26f296427164556256343429d5b1309f833339f21",
            name = "Bybit Wallet",
            imageUrl = logoUrlForImageId("17e18b16-7e44-4b23-8955-08bb1c549a00", projectId),
            nativeScheme = "bybitapp://",
            universalUrl = "",
            homepage = "https://www.bybit.com/web3",
            accentColor = Color(0xFFF7A600)
        ),
        WcExplorerWallet(
            id = "5d9f139583a8e50f5d4ef8c38b136270e5e78842ef7b7c38a33a5c22c2a3cb00",
            name = "Gate Web3",
            imageUrl = logoUrlForImageId("ab9f3d9a-a2a0-467b-9d16-41d58c73f300", projectId),
            nativeScheme = "gateio://",
            universalUrl = "",
            homepage = "https://www.gate.io/web3",
            accentColor = Color(0xFF2354E6)
        ),
        WcExplorerWallet(
            id = "ef333840daf915aafdc4a004525502d6d49d77bd9c65e0642dbaefb3c2893bef",
            name = "imToken",
            imageUrl = logoUrlForImageId("c0bc09d0-9482-47c3-2f93-4e2c2f13b300", projectId),
            nativeScheme = "imtokenv2://",
            universalUrl = "",
            homepage = "https://token.im",
            accentColor = Color(0xFF11C4D1)
        ),
        WcExplorerWallet(
            id = "cf21952a9bc8108bf13b12c92443751e2cc388d2703f942119d4c07a1b8b42d9",
            name = "Argent",
            imageUrl = logoUrlForImageId("c1ef48c3-76d3-411f-a76f-b23494647700", projectId),
            nativeScheme = "argent://",
            universalUrl = "https://argent.link",
            homepage = "https://www.argent.xyz",
            accentColor = Color(0xFFFF875B)
        ),
        WcExplorerWallet(
            id = "6adb6082c909901b9e7189af3a4a0223102cd6f8d5c39e39cfa37497df5fa540",
            name = "Coin98 Wallet",
            imageUrl = logoUrlForImageId("dee547be-936a-4c92-9e3f-7a2350a62e00", projectId),
            nativeScheme = "coin98://",
            universalUrl = "https://coin98.com",
            homepage = "https://wallet.coin98.com",
            accentColor = Color(0xFFE5B842)
        ),
        WcExplorerWallet(
            id = "2b520e3170d752400720df86cf4a72f4b86a9385f99b8a18691fb85a7fd37e72",
            name = "IronWallet",
            imageUrl = logoUrlForImageId("2f20b01e-26e9-4fd2-46c9-80a8d7e82200", projectId),
            nativeScheme = "ironwallet://",
            universalUrl = "",
            homepage = "https://ironwallet.io",
            accentColor = Color(0xFF4F8BFF)
        ),
        WcExplorerWallet(
            id = "58f23210b39f40196e8c7f33bc4bb94a1f62e39a768d3ad5b5a8e6f71b689aa0",
            name = "Fireblocks",
            imageUrl = logoUrlForImageId("7e1514ba-932d-415d-1bdb-bccb6c2d3000", projectId),
            nativeScheme = "fireblocks-wc://",
            universalUrl = "",
            homepage = "https://www.fireblocks.com",
            accentColor = Color(0xFF1D4ED8)
        ),
        WcExplorerWallet(
            id = "84b43e8ddcd18e921ef4c586c29e3d1ba7c1032b7e412c2b202295f518b41f77",
            name = "MathWallet",
            imageUrl = logoUrlForImageId("27d31e53-1143-4b88-e498-20eb93a5a100", projectId),
            nativeScheme = "mathwallet://",
            universalUrl = "",
            homepage = "https://mathwallet.org",
            accentColor = Color(0xFF9CA3AF)
        ),
        WcExplorerWallet(
            id = "2c81da3add65899baeac53758a07e652eea46dbd5193f854a774b7aa5e8b7d42",
            name = "Tangem",
            imageUrl = logoUrlForImageId("bf8911b6-0529-4a1b-94d0-6b4e93db1000", projectId),
            nativeScheme = "tangem://",
            universalUrl = "https://app.tangem.com",
            homepage = "https://tangem.com",
            accentColor = Color(0xFF38BDF8)
        ),
        WcExplorerWallet(
            id = "a395dbfc92b5519cbd1cc6937a4e79830187daaeb2c6fcdf9b6cce4255f2dcd5",
            name = "Kraken Wallet",
            imageUrl = logoUrlForImageId("93c23309-b6d4-4be4-5f55-68557d3e7600", projectId),
            nativeScheme = "krakenwallet://",
            universalUrl = "",
            homepage = "https://www.kraken.com/wallet",
            accentColor = Color(0xFF7132F5)
        ),
        WcExplorerWallet(
            id = "be49f0a78d6ea1beed3804c3a6b62ea71f568d58d9df8097f3d61c7c9baf293d",
            name = "1Key Wallet",
            imageUrl = logoUrlForImageId("139fb4fa-03a3-4605-8d8a-7468c89bb600", projectId),
            nativeScheme = "onekey-wallet://",
            universalUrl = "https://app.onekey.so",
            homepage = "https://onekey.so",
            accentColor = Color(0xFF00B812)
        )
    )

    suspend fun fetchExplorerWallets(
        projectId: String,
        search: String = "",
        page: Int = 1,
        entries: Int = 80
    ): Result<Pair<List<WcExplorerWallet>, Int>> = withContext(Dispatchers.IO) {
        try {
            val cleanProjectId = projectId.replace(Regex("[^a-zA-Z0-9_-]"), "")
            val urlBuilder = StringBuilder("https://explorer-api.walletconnect.com/v3/wallets")
                .append("?projectId=").append(URLEncoder.encode(cleanProjectId, "UTF-8"))
                .append("&entries=").append(entries)
                .append("&page=").append(page)
            if (search.isNotBlank()) {
                urlBuilder.append("&search=").append(URLEncoder.encode(search.trim(), "UTF-8"))
            }

            val request = Request.Builder()
                .url(urlBuilder.toString())
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val raw = response.body?.string().orEmpty()
                if (raw.isBlank()) {
                    return@withContext Result.success(emptyList<WcExplorerWallet>() to 0)
                }

                val root = JSONObject(raw)
                val total = root.optInt("total", root.optInt("count", 0))
                val listings = root.optJSONObject("listings") ?: return@withContext Result.success(emptyList<WcExplorerWallet>() to total)

                val palette = listOf(
                    Color(0xFF3B99FC),
                    Color(0xFFF6851B),
                    Color(0xFF0ECB81),
                    Color(0xFFAB9FF2),
                    Color(0xFFF0B90B),
                    Color(0xFF00F0FF),
                    Color(0xFFFC72FF),
                    Color(0xFF6366F1)
                )

                val parsed = mutableListOf<WcExplorerWallet>()
                val keys = listings.keys()
                var idx = 0
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = listings.optJSONObject(key) ?: continue
                    val name = obj.optString("name", "").trim()
                    if (name.isBlank()) continue
                    val imageId = obj.optString("image_id", "").trim()
                    val imageUrlObj = obj.optJSONObject("image_url")
                    val imageUrl = imageUrlObj?.optString("md", "").orEmpty().ifBlank {
                        logoUrlForImageId(imageId, cleanProjectId)
                    }
                    val mobileObj = obj.optJSONObject("mobile")
                    val nativeScheme = mobileObj?.optString("native", "").orEmpty().trim()
                    val universalUrl = mobileObj?.optString("universal", "").orEmpty().trim()
                    val homepage = obj.optString("homepage", "").trim()

                    parsed.add(
                        WcExplorerWallet(
                            id = obj.optString("id", key),
                            name = name,
                            imageUrl = imageUrl,
                            nativeScheme = nativeScheme,
                            universalUrl = universalUrl,
                            homepage = homepage,
                            accentColor = palette[idx % palette.size],
                            isCertified = obj.optBoolean("is_verified", true)
                        )
                    )
                    idx++
                }
                Result.success(parsed to total)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadWalletIconBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext null
        bitmapCache.get(url)?.let { return@withContext it }
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val bytes = resp.body?.bytes() ?: return@withContext null
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
                val imgBmp = bmp.asImageBitmap()
                bitmapCache.put(url, imgBmp)
                imgBmp
            }
        } catch (_: Exception) {
            null
        }
    }

    fun buildWalletConnectLaunchUrls(wallet: WcExplorerWallet, wcUri: String): List<String> {
        val encodedUri = URLEncoder.encode(wcUri, "UTF-8")
        val candidates = mutableListOf<String>()
        val native = wallet.nativeScheme.trim()
        if (native.isNotBlank()) {
            val formatted = when {
                native.endsWith("://") -> "${native}wc?uri=$encodedUri"
                native.endsWith("/") -> "${native}wc?uri=$encodedUri"
                native.contains("?") -> "$native&uri=$encodedUri"
                else -> "$native/wc?uri=$encodedUri"
            }
            candidates.add(formatted)
        }
        val universal = wallet.universalUrl.trim()
        if (universal.isNotBlank()) {
            val base = universal.trimEnd('/')
            candidates.add("$base/wc?uri=$encodedUri")
        }
        candidates.add(wcUri)
        if (wallet.homepage.isNotBlank()) {
            candidates.add(wallet.homepage)
        }
        return candidates.distinct()
    }
}
