package com.chessroyale.api;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ApiClient_ProvideChessRoyaleApiFactory implements Factory<ChessRoyaleApi> {
  private final Provider<Retrofit> retrofitProvider;

  public ApiClient_ProvideChessRoyaleApiFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public ChessRoyaleApi get() {
    return provideChessRoyaleApi(retrofitProvider.get());
  }

  public static ApiClient_ProvideChessRoyaleApiFactory create(Provider<Retrofit> retrofitProvider) {
    return new ApiClient_ProvideChessRoyaleApiFactory(retrofitProvider);
  }

  public static ChessRoyaleApi provideChessRoyaleApi(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(ApiClient.INSTANCE.provideChessRoyaleApi(retrofit));
  }
}
