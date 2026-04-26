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
public final class PuzzleRepository_Factory implements Factory<PuzzleRepository> {
  private final Provider<ChessRoyaleApi> apiProvider;

  public PuzzleRepository_Factory(Provider<ChessRoyaleApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public PuzzleRepository get() {
    return newInstance(apiProvider.get());
  }

  public static PuzzleRepository_Factory create(Provider<ChessRoyaleApi> apiProvider) {
    return new PuzzleRepository_Factory(apiProvider);
  }

  public static PuzzleRepository newInstance(ChessRoyaleApi api) {
    return new PuzzleRepository(api);
  }
}
