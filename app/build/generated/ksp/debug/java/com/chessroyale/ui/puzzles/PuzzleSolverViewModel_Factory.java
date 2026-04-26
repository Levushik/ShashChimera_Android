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
public final class PuzzleSolverViewModel_Factory implements Factory<PuzzleSolverViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public PuzzleSolverViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public PuzzleSolverViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static PuzzleSolverViewModel_Factory create(
      Provider<DualEngineController> enginesProvider) {
    return new PuzzleSolverViewModel_Factory(enginesProvider);
  }

  public static PuzzleSolverViewModel newInstance(DualEngineController engines) {
    return new PuzzleSolverViewModel(engines);
  }
}
