# ApiClient.kt

Hilt `@Module` (`SingletonComponent`) — настраивает Retrofit + OkHttpClient + `ChessRoyaleApi`.

## BASE_URL

`http://10.0.2.2:8000/` — localhost через Android emulator.
Для реального устройства: IP сервера или продакшн-домен.

## Provides

| Bean | Тип | Описание |
|------|-----|---------|
| `AuthTokenStore` | `@Singleton` | In-memory JWT токен (заменить на EncryptedSharedPreferences) |
| `OkHttpClient` | `@Singleton` | + `AuthInterceptor` (Bearer) + `HttpLoggingInterceptor` (BASIC) |
| `Retrofit` | `@Singleton` | `GsonConverterFactory`, `BASE_URL` |
| `ChessRoyaleApi` | `@Singleton` | `retrofit.create(ChessRoyaleApi::class.java)` |

## AuthInterceptor

Если `tokenStore.accessToken != null` → добавляет `Authorization: Bearer <token>` к каждому запросу.

## AuthTokenStore

`@Volatile var accessToken: String?` — устанавливается после успешного `login()` / `refresh()`.
