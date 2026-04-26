package com.chessroyale.ui.game;

import com.chessroyale.engine.DualEngineController;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class GameViewModel_Factory implements Factory<GameViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public GameViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public GameViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static GameViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new GameViewModel_Factory(enginesProvider);
  }

  public static GameViewModel newInstance(DualEngineController engines) {
    return new GameViewModel(engines);
  }
}
