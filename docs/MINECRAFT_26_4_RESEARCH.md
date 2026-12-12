# Minecraft Java 26.4: rasmiy manbalar tekshiruvi

Tekshirilgan sana: **2026-12-12**. Quyidagi versiyalar shu tekshiruvdagi holat; ular keyin o‘zgarishi mumkin. Faqat Mojang va tegishli loaderlarning birlamchi manbalari ishlatildi. Kod o‘zgartirilmadi.

## Nashr va Java

Mojangning jonli manifesti `latest.release = 26.4`, `latest.snapshot = 26.4.1-rc-1` qaytardi. `26.4` yozuvi `type = release`, `releaseTime = 2026-12-08T09:55:40+00:00`; `26.4.1-rc-1` esa `type = snapshot`, `releaseTime = 2026-12-10T10:08:56+00:00`. Shunday qilib **26.4 mavjud va barqaror nashr**, 26.4.1 esa tekshiruvda hali release candidate edi. [Mojang version manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json).

26.4 versiya metama’lumotida `javaVersion.majorVersion = 25`, komponent `java-runtime-epsilon`. Build va ishga tushirish uchun Java 25 asos qilib olinadi; loaderning o‘ziga tegishli pastroq `min_java_version` qiymatini o‘yinning Java talabi bilan adashtirmaslik kerak. [26.4 versiya JSON](https://piston-meta.mojang.com/v1/packages/3a6156214e8e872d28b5b9e8a0ec6d668db7508c/26.4.json).

## Loader va toolchain holati

| Ekotizim | Jonli rasmiy dalil | Mazmuni |
|---|---|---|
| Fabric | `26.4` uchun birinchi loader `0.20.1`, `stable: true` | 26.4 targeti mavjud. [Fabric Meta](https://meta.fabricmc.net/v2/versions/loader/26.4) |
| Fabric API | Eng oxirgi `+26.4` artefakt `0.169.3+26.4`; umumiy latest `0.169.3+26.4.1` | Aynan 26.4 uchun dependency tanlash kerak. [Fabric API Maven metadata](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml) |
| Forge | Download Latest: `26.4 - 67.0.4`, sana 2026-12-11; MDK ham bor | Forge 26.4 mavjud. Sahifa latest ko‘rsatadi, alohida recommended maqomini ushbu tekshiruv tasdiqlamadi. [Forge downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_26.4.html) |
| NeoForge | Latest `26.4.0.21-beta` | 26.4 artefaktlari mavjud, hozirgi qator beta. [NeoForge Maven metadata](https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml) |
| Quilt | Game ro‘yxati `26.4-pre-1` bilan boshlanadi; final `26.4` yo‘q; `/loader/26.4` HTTP 404 qaytardi | Rasmiy metama’lumotda final 26.4 targeti tasdiqlanmadi. Bu umuman ishlay olmaydi degani emas; sinovsiz qo‘llab-quvvatlash va’da qilinmaydi. [Quilt game metadata](https://meta.quiltmc.org/v3/versions/game), [26.4 endpoint](https://meta.quiltmc.org/v3/versions/loader/26.4) |

Fabricning 2026-12-08 blogi **Loom 1.19**, **Gradle 9.8.0**, Loader **0.20.1** tavsiya qiladi. Tekshiruvda Loom Maven `latest` qiymati `1.20-SNAPSHOT`, oxirgi oddiy versiyasi `1.20.1`; bu blog tavsiyasidan keyingi metadata, uni avtomatik ravishda majburiy yangilanish deb talqin qilmaslik kerak. [Fabric 26.4 blog](https://fabricmc.net/2026/12/08/264.html), [Loom metadata](https://maven.fabricmc.net/net/fabricmc/fabric-loom/maven-metadata.xml).

## FPS mod uchun ahamiyatli o‘zgarishlar

Mojang 26.4 nashr qaydlari Vulkan standart grafik backend bo‘lganini, Vulkan 1.2 bo‘lmasa OpenGL fallback ishlatilishini bildiradi. `Improved Fog` alohida parametr; zaif qurilmada xarajati sezilishi mumkin. JVM heap endi tizim RAMining 25 foizigacha, maksimum 4 GB qilib avtomatik tanlanadi; startup argumentlari uni almashtira oladi. F3 qayta ishlangan va `chunk_section_status` yuqori render masofasida o‘zi unumdorlikka ta’sir qiladi. [Mojang 26.4 release notes](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4).

Fabric portlash qaydlari `BuiltInClientRegistries` asosidagi client registratsiyalarini, eski renderer registry yordamchilarining olib tashlanganini, `GuiGraphicsExtractor` ichidan mouse/delta olishni ko‘rsatadi. Brigadier `.suggests`/`.requires` kodi kompilyatsiyadan o‘tsa ham, yangi serializatsiya talabiga moslanmasa world yuklanishida yiqilishi mumkin. FPS overlay, sozlamalar ekrani yoki diagnostik buyruq yozishda eski API nusxalanmasin. [Fabric 26.4 migration notes](https://fabricmc.net/2026/12/08/264.html).

NeoForged vanilla migration primerida `QuadInstance` per-vertex ranglari o‘rniga brightness short kelgani, rang endi butun quad tintiga aylangani, `RenderPipeline`lar dinamik cache/lazy tuzilishga o‘tgani bayon etilgan. Render ichki qismlariga mixin kiritilsa, aynan 26.4 targetdagi imzo va oqim tekshirilishi shart. Bu primer loaderga xos emas, vanilla o‘zgarishlarini tushuntiradi. [NeoForged 26.3 → 26.4 primer](https://github.com/neoforged/.github/blob/main/primers/26.4/index.md).

## Amaliy xulosa va tekshiruv chegarasi

Yangi klient FPS modini **26.4 + Java 25 + Fabric Loader 0.20.1** asosida ishlab chiqish uchun rasmiy target mavjud. Fabric API kerak bo‘lsa `0.169.3+26.4` aniq target sifatida tanlanadi. Renderingni almashtiruvchi agressiv patchdan oldin vanilla parametrlar va o‘lchanadigan klient oqimi tanlanishi — yuqoridagi backend/API o‘zgarishlaridan chiqarilgan muhandislik qarori.

Bu hujjat reliz/artefakt mavjudligini tasdiqlaydi. Gradle resolution, kompilyatsiya, klient ishga tushishi, Vulkan/OpenGL grafik to‘g‘riligi, FPS oshishi yoki boshqa modlar bilan moslik bu tadqiqotda sinovdan o‘tkazilmadi. FPS foydasi bir xil world, masofa, grafik preset, GPU/backend va takrorlanuvchi o‘lchov bilan alohida tekshiriladi.
