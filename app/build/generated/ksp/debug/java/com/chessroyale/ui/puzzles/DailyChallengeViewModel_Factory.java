package com.chessroyale.ui.puzzles;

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
public final class DailyChallengeViewModel_Factory implements Factory<DailyChallengeViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public DailyChallengeViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public DailyChallengeViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static DailyChallengeViewModel_Factory create(
      Provider<DualEngineController> enginesProvider) {
    return new DailyChallengeViewModel_Factory(enginesProvider);
  }

  public static DailyChallengeViewModel newInstance(DualEngineController engines) {
    return new DailyChallengeViewModel(engines);
  }
}
