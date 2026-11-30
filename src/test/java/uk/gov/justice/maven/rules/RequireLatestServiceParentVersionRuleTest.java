package uk.gov.justice.maven.rules;

import org.apache.maven.enforcer.rule.api.EnforcerRuleException;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.justice.maven.rules.service.ArtifactFinder;
import uk.gov.justice.maven.rules.service.ArtifactFinderFactory;
import uk.gov.justice.maven.rules.service.DependencyVersionCheckingService;
import uk.gov.justice.maven.rules.service.RuleException;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequireLatestServiceParentVersionRuleTest {

    private static final String PROJECT_EXPRESSION = "${project}";
    private static final String ERROR_MESSAGE = "error";

    @Mock
    private DependencyVersionCheckingService dependencyVersionCheckingService;

    @Mock
    private ArtifactFinderFactory artifactFinderFactory;

    @InjectMocks
    private RequireLatestServiceParentVersionRule requireLatestServiceParentVersionRule;

    @BeforeEach
    void setUp() {
        requireLatestServiceParentVersionRule = new RequireLatestServiceParentVersionRule(dependencyVersionCheckingService, artifactFinderFactory);
    }

    @Nested
    class ExecuteTest {

        private MavenProject mavenProject;
        private Log log;
        private ArtifactFinder artifactFinder;
        private EnforcerRuleHelper enforcerRuleHelper;

        @BeforeEach
        void setUp() {
            mavenProject = new MavenProject();
            log = mock(Log.class);
            artifactFinder = mock(ArtifactFinder.class);
            enforcerRuleHelper = mock(EnforcerRuleHelper.class);
        }

        @Test
        void shouldExecuteServiceCheckingVersionMismatches() throws Exception {
            when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenReturn(mavenProject);
            when(enforcerRuleHelper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper)).thenReturn(artifactFinder);
            requireLatestServiceParentVersionRule.execute(enforcerRuleHelper);

            verify(dependencyVersionCheckingService).checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log);
        }

        @Test
        void shouldConvertRuleExceptionAndRethrow() throws Exception {
            when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenReturn(mavenProject);
            when(enforcerRuleHelper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper)).thenReturn(artifactFinder);
            doThrow(new RuleException(ERROR_MESSAGE, List.of())).when(dependencyVersionCheckingService).checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log);

            final EnforcerRuleException e = assertThrows(EnforcerRuleException.class, () -> requireLatestServiceParentVersionRule.execute(enforcerRuleHelper));

            assertThat(e.getMessage(), is("error, []"));
        }

        @Test
        void shouldConvertExceptionAndRethrow() throws Exception {
            when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenReturn(mavenProject);
            when(enforcerRuleHelper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper)).thenReturn(artifactFinder);
            doThrow(new RuntimeException(ERROR_MESSAGE)).when(dependencyVersionCheckingService).checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log);

            final EnforcerRuleException e = assertThrows(EnforcerRuleException.class, () -> requireLatestServiceParentVersionRule.execute(enforcerRuleHelper));

            assertThat(e.getMessage(), is(ERROR_MESSAGE));
        }
    }

    @Test
    void hasDefaultConstructorForMavenToInitialiseRule() {
        assertNotNull(new RequireLatestServiceParentVersionRule());
    }

    @Test
    void isCacheable() {
        assertThat(requireLatestServiceParentVersionRule.isCacheable(), is(false));
    }

    @Test
    void isResultValid() {
        assertThat(requireLatestServiceParentVersionRule.isResultValid(requireLatestServiceParentVersionRule), is(false));
    }

    @Test
    void getCacheId() {
        assertThat(requireLatestServiceParentVersionRule.getCacheId(), is(""));
    }

}