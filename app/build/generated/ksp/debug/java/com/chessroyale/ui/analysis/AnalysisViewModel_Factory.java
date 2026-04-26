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
public final class AnalysisViewModel_Factory implements Factory<AnalysisViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public AnalysisViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public AnalysisViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static AnalysisViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new AnalysisViewModel_Factory(enginesProvider);
  }

  public static AnalysisViewModel newInstance(DualEngineController engines) {
    return new AnalysisViewModel(engines);
  }
}
