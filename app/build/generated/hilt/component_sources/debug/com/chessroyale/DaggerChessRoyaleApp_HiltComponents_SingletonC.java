package com.chessroyale;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.chessroyale.api.ApiClient_ProvideAuthTokenStoreFactory;
import com.chessroyale.api.ApiClient_ProvideChessRoyaleApiFactory;
import com.chessroyale.api.ApiClient_ProvideOkHttpClientFactory;
import com.chessroyale.api.ApiClient_ProvideRetrofitFactory;
import com.chessroyale.api.AuthTokenStore;
import com.chessroyale.api.ChessRoyaleApi;
import com.chessroyale.engine.DualEngineController;
import com.chessroyale.engine.EngineBootstrapper;
import com.chessroyale.engine.EngineService;
import com.chessroyale.engine.EngineService_MembersInjector;
import com.chessroyale.engine.EngineSettingsStore;
import com.chessroyale.ui.MainActivity;
import com.chessroyale.ui.MainActivity_MembersInjector;
import com.chessroyale.ui.analysis.AnalysisFragment;
import com.chessroyale.ui.analysis.AnalysisViewModel;
import com.chessroyale.ui.analysis.AnalysisViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.analysis.CrossEvalFragment;
import com.chessroyale.ui.analysis.CrossEvalViewModel;
import com.chessroyale.ui.analysis.CrossEvalViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.analysis.ImportFragment;
import com.chessroyale.ui.analysis.ImportViewModel;
import com.chessroyale.ui.analysis.ImportViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.analysis.OracleFragment;
import com.chessroyale.ui.analysis.OracleViewModel;
import com.chessroyale.ui.analysis.OracleViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.game.GameFragment;
import com.chessroyale.ui.game.GameSetupFragment;
import com.chessroyale.ui.game.GameViewModel;
import com.chessroyale.ui.game.GameViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.game.ResultFragment;
import com.chessroyale.ui.profile.ProfileFragment;
import com.chessroyale.ui.profile.ProfileViewModel;
import com.chessroyale.ui.profile.ProfileViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.puzzles.AchievementsFragment;
import com.chessroyale.ui.puzzles.AchievementsViewModel;
import com.chessroyale.ui.puzzles.AchievementsViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.puzzles.ArenasFragment;
import com.chessroyale.ui.puzzles.ArenasViewModel;
import com.chessroyale.ui.puzzles.ArenasViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.puzzles.DailyChallengeFragment;
import com.chessroyale.ui.puzzles.DailyChallengeViewModel;
import com.chessroyale.ui.puzzles.DailyChallengeViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.puzzles.PuzzleHomeFragment;
import com.chessroyale.ui.puzzles.PuzzleSolverFragment;
import com.chessroyale.ui.puzzles.PuzzleSolverViewModel;
import com.chessroyale.ui.puzzles.PuzzleSolverViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.sensei.GuidedGameFragment;
import com.chessroyale.ui.sensei.GuidedGameViewModel;
import com.chessroyale.ui.sensei.GuidedGameViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.sensei.OpeningTrainerFragment;
import com.chessroyale.ui.sensei.OpeningTrainerViewModel;
import com.chessroyale.ui.sensei.OpeningTrainerViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.sensei.RadarFragment;
import com.chessroyale.ui.sensei.RadarViewModel;
import com.chessroyale.ui.sensei.RadarViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.sensei.ReviewFragment;
import com.chessroyale.ui.sensei.ReviewViewModel;
import com.chessroyale.ui.sensei.ReviewViewModel_HiltModules_KeyModule_ProvideFactory;
import com.chessroyale.ui.sensei.SenseiHomeFragment;
import com.chessroyale.ui.sensei.TrainingFragment;
import com.chessroyale.ui.sensei.TrainingViewModel;
import com.chessroyale.ui.sensei.TrainingViewModel_HiltModules_KeyModule_ProvideFactory;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SetBuilder;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;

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
public final class DaggerChessRoyaleApp_HiltComponents_SingletonC {
  private DaggerChessRoyaleApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public ChessRoyaleApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements ChessRoyaleApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements ChessRoyaleApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements ChessRoyaleApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements ChessRoyaleApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements ChessRoyaleApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements ChessRoyaleApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements ChessRoyaleApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public ChessRoyaleApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends ChessRoyaleApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends ChessRoyaleApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public void injectAnalysisFragment(AnalysisFragment analysisFragment) {
    }

    @Override
    public void injectCrossEvalFragment(CrossEvalFragment crossEvalFragment) {
    }

    @Override
    public void injectImportFragment(ImportFragment importFragment) {
    }

    @Override
    public void injectOracleFragment(OracleFragment oracleFragment) {
    }

    @Override
    public void injectGameFragment(GameFragment gameFragment) {
    }

    @Override
    public void injectGameSetupFragment(GameSetupFragment gameSetupFragment) {
    }

    @Override
    public void injectResultFragment(ResultFragment resultFragment) {
    }

    @Override
    public void injectProfileFragment(ProfileFragment profileFragment) {
    }

    @Override
    public void injectAchievementsFragment(AchievementsFragment achievementsFragment) {
    }

    @Override
    public void injectArenasFragment(ArenasFragment arenasFragment) {
    }

    @Override
    public void injectDailyChallengeFragment(DailyChallengeFragment dailyChallengeFragment) {
    }

    @Override
    public void injectPuzzleHomeFragment(PuzzleHomeFragment puzzleHomeFragment) {
    }

    @Override
    public void injectPuzzleSolverFragment(PuzzleSolverFragment puzzleSolverFragment) {
    }

    @Override
    public void injectGuidedGameFragment(GuidedGameFragment guidedGameFragment) {
    }

    @Override
    public void injectOpeningTrainerFragment(OpeningTrainerFragment openingTrainerFragment) {
    }

    @Override
    public void injectRadarFragment(RadarFragment radarFragment) {
    }

    @Override
    public void injectReviewFragment(ReviewFragment reviewFragment) {
    }

    @Override
    public void injectSenseiHomeFragment(SenseiHomeFragment senseiHomeFragment) {
    }

    @Override
    public void injectTrainingFragment(TrainingFragment trainingFragment) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends ChessRoyaleApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends ChessRoyaleApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Set<String> getViewModelKeys() {
      return SetBuilder.<String>newSetBuilder(15).add(AchievementsViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(AnalysisViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(ArenasViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(CrossEvalViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(DailyChallengeViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(GameViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(GuidedGameViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(ImportViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(OpeningTrainerViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(OracleViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(ProfileViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(PuzzleSolverViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(RadarViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(ReviewViewModel_HiltModules_KeyModule_ProvideFactory.provide()).add(TrainingViewModel_HiltModules_KeyModule_ProvideFactory.provide()).build();
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectDualEngine(instance, singletonCImpl.dualEngineControllerProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends ChessRoyaleApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AchievementsViewModel> achievementsViewModelProvider;

    private Provider<AnalysisViewModel> analysisViewModelProvider;

    private Provider<ArenasViewModel> arenasViewModelProvider;

    private Provider<CrossEvalViewModel> crossEvalViewModelProvider;

    private Provider<DailyChallengeViewModel> dailyChallengeViewModelProvider;

    private Provider<GameViewModel> gameViewModelProvider;

    private Provider<GuidedGameViewModel> guidedGameViewModelProvider;

    private Provider<ImportViewModel> importViewModelProvider;

    private Provider<OpeningTrainerViewModel> openingTrainerViewModelProvider;

    private Provider<OracleViewModel> oracleViewModelProvider;

    private Provider<ProfileViewModel> profileViewModelProvider;

    private Provider<PuzzleSolverViewModel> puzzleSolverViewModelProvider;

    private Provider<RadarViewModel> radarViewModelProvider;

    private Provider<ReviewViewModel> reviewViewModelProvider;

    private Provider<TrainingViewModel> trainingViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.achievementsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.analysisViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.arenasViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.crossEvalViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.dailyChallengeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.gameViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.guidedGameViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.importViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.openingTrainerViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.oracleViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.profileViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
      this.puzzleSolverViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 11);
      this.radarViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 12);
      this.reviewViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 13);
      this.trainingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 14);
    }

    @Override
    public Map<String, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(15).put("com.chessroyale.ui.puzzles.AchievementsViewModel", ((Provider) achievementsViewModelProvider)).put("com.chessroyale.ui.analysis.AnalysisViewModel", ((Provider) analysisViewModelProvider)).put("com.chessroyale.ui.puzzles.ArenasViewModel", ((Provider) arenasViewModelProvider)).put("com.chessroyale.ui.analysis.CrossEvalViewModel", ((Provider) crossEvalViewModelProvider)).put("com.chessroyale.ui.puzzles.DailyChallengeViewModel", ((Provider) dailyChallengeViewModelProvider)).put("com.chessroyale.ui.game.GameViewModel", ((Provider) gameViewModelProvider)).put("com.chessroyale.ui.sensei.GuidedGameViewModel", ((Provider) guidedGameViewModelProvider)).put("com.chessroyale.ui.analysis.ImportViewModel", ((Provider) importViewModelProvider)).put("com.chessroyale.ui.sensei.OpeningTrainerViewModel", ((Provider) openingTrainerViewModelProvider)).put("com.chessroyale.ui.analysis.OracleViewModel", ((Provider) oracleViewModelProvider)).put("com.chessroyale.ui.profile.ProfileViewModel", ((Provider) profileViewModelProvider)).put("com.chessroyale.ui.puzzles.PuzzleSolverViewModel", ((Provider) puzzleSolverViewModelProvider)).put("com.chessroyale.ui.sensei.RadarViewModel", ((Provider) radarViewModelProvider)).put("com.chessroyale.ui.sensei.ReviewViewModel", ((Provider) reviewViewModelProvider)).put("com.chessroyale.ui.sensei.TrainingViewModel", ((Provider) trainingViewModelProvider)).build();
    }

    @Override
    public Map<String, Object> getHiltViewModelAssistedMap() {
      return Collections.<String, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.chessroyale.ui.puzzles.AchievementsViewModel 
          return (T) new AchievementsViewModel();

          case 1: // com.chessroyale.ui.analysis.AnalysisViewModel 
          return (T) new AnalysisViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 2: // com.chessroyale.ui.puzzles.ArenasViewModel 
          return (T) new ArenasViewModel();

          case 3: // com.chessroyale.ui.analysis.CrossEvalViewModel 
          return (T) new CrossEvalViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 4: // com.chessroyale.ui.puzzles.DailyChallengeViewModel 
          return (T) new DailyChallengeViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 5: // com.chessroyale.ui.game.GameViewModel 
          return (T) new GameViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 6: // com.chessroyale.ui.sensei.GuidedGameViewModel 
          return (T) new GuidedGameViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 7: // com.chessroyale.ui.analysis.ImportViewModel 
          return (T) new ImportViewModel();

          case 8: // com.chessroyale.ui.sensei.OpeningTrainerViewModel 
          return (T) new OpeningTrainerViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 9: // com.chessroyale.ui.analysis.OracleViewModel 
          return (T) new OracleViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 10: // com.chessroyale.ui.profile.ProfileViewModel 
          return (T) new ProfileViewModel();

          case 11: // com.chessroyale.ui.puzzles.PuzzleSolverViewModel 
          return (T) new PuzzleSolverViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 12: // com.chessroyale.ui.sensei.RadarViewModel 
          return (T) new RadarViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 13: // com.chessroyale.ui.sensei.ReviewViewModel 
          return (T) new ReviewViewModel(singletonCImpl.dualEngineControllerProvider.get());

          case 14: // com.chessroyale.ui.sensei.TrainingViewModel 
          return (T) new TrainingViewModel(singletonCImpl.dualEngineControllerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends ChessRoyaleApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends ChessRoyaleApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectEngineService(EngineService engineService) {
      injectEngineService2(engineService);
    }

    @CanIgnoreReturnValue
    private EngineService injectEngineService2(EngineService instance) {
      EngineService_MembersInjector.injectDualEngine(instance, singletonCImpl.dualEngineControllerProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends ChessRoyaleApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<EngineSettingsStore> engineSettingsStoreProvider;

    private Provider<EngineBootstrapper> engineBootstrapperProvider;

    private Provider<AuthTokenStore> provideAuthTokenStoreProvider;

    private Provider<OkHttpClient> provideOkHttpClientProvider;

    private Provider<Retrofit> provideRetrofitProvider;

    private Provider<ChessRoyaleApi> provideChessRoyaleApiProvider;

    private Provider<DualEngineController> dualEngineControllerProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.engineSettingsStoreProvider = DoubleCheck.provider(new SwitchingProvider<EngineSettingsStore>(singletonCImpl, 1));
      this.engineBootstrapperProvider = DoubleCheck.provider(new SwitchingProvider<EngineBootstrapper>(singletonCImpl, 2));
      this.provideAuthTokenStoreProvider = DoubleCheck.provider(new SwitchingProvider<AuthTokenStore>(singletonCImpl, 6));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 5));
      this.provideRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 4));
      this.provideChessRoyaleApiProvider = DoubleCheck.provider(new SwitchingProvider<ChessRoyaleApi>(singletonCImpl, 3));
      this.dualEngineControllerProvider = DoubleCheck.provider(new SwitchingProvider<DualEngineController>(singletonCImpl, 0));
    }

    @Override
    public void injectChessRoyaleApp(ChessRoyaleApp chessRoyaleApp) {
      injectChessRoyaleApp2(chessRoyaleApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private ChessRoyaleApp injectChessRoyaleApp2(ChessRoyaleApp instance) {
      ChessRoyaleApp_MembersInjector.injectDualEngine(instance, dualEngineControllerProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.chessroyale.engine.DualEngineController 
          return (T) new DualEngineController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.engineSettingsStoreProvider.get(), singletonCImpl.engineBootstrapperProvider.get(), singletonCImpl.provideChessRoyaleApiProvider.get());

          case 1: // com.chessroyale.engine.EngineSettingsStore 
          return (T) new EngineSettingsStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.chessroyale.engine.EngineBootstrapper 
          return (T) new EngineBootstrapper(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.engineSettingsStoreProvider.get());

          case 3: // com.chessroyale.api.ChessRoyaleApi 
          return (T) ApiClient_ProvideChessRoyaleApiFactory.provideChessRoyaleApi(singletonCImpl.provideRetrofitProvider.get());

          case 4: // retrofit2.Retrofit 
          return (T) ApiClient_ProvideRetrofitFactory.provideRetrofit(singletonCImpl.provideOkHttpClientProvider.get());

          case 5: // okhttp3.OkHttpClient 
          return (T) ApiClient_ProvideOkHttpClientFactory.provideOkHttpClient(singletonCImpl.provideAuthTokenStoreProvider.get());

          case 6: // com.chessroyale.api.AuthTokenStore 
          return (T) ApiClient_ProvideAuthTokenStoreFactory.provideAuthTokenStore();

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
