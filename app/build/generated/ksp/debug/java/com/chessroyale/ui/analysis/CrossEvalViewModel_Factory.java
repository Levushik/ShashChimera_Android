package com.chessroyale.ui.analysis;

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
public final class CrossEvalViewModel_Factory implements Factory<CrossEvalViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public CrossEvalViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public CrossEvalViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static CrossEvalViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new CrossEvalViewModel_Factory(enginesProvider);
  }

  public static CrossEvalViewModel newInstance(DualEngineController engines) {
    return new CrossEvalViewModel(engines);
  }
}
