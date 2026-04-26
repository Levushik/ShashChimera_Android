package com.chessroyale.data.repositories;

import com.chessroyale.api.ChessRoyaleApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class GameRepository_Factory implements Factory<GameRepository> {
  private final Provider<ChessRoyaleApi> apiProvider;

  public GameRepository_Factory(Provider<ChessRoyaleApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public GameRepository get() {
    return newInstance(apiProvider.get());
  }

  public static GameRepository_Factory create(Provider<ChessRoyaleApi> apiProvider) {
    return new GameRepository_Factory(apiProvider);
  }

  public static GameRepository newInstance(ChessRoyaleApi api) {
    return new GameRepository(api);
  }
}
