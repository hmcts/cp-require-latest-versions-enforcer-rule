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
class RequireLatestDependencyVersionRuleTest {

    private static final List<String> artifacts = List.of("common-core-domain");

    @Mock
    private DependencyVersionCheckingService dependencyVersionCheckingService;

    @Mock
    private ArtifactFinderFactory artifactFinderFactory;

    @InjectMocks
    private RequireLatestDependencyVersionRule requireLatestDependencyVersionRule;

    @BeforeEach
    void setUp() {
        requireLatestDependencyVersionRule = new RequireLatestDependencyVersionRule(dependencyVersionCheckingService, artifactFinderFactory);
        requireLatestDependencyVersionRule.setArtifactIds(artifacts);
    }

    @Nested
    class ExecuteTest {

        private MavenProject mavenProject;
        private Log log;
        private ArtifactFinder artifactFinder;
        private EnforcerRuleHelper helper;

        @BeforeEach
        void setUp() {
            mavenProject = new MavenProject();
            log = mock(Log.class);
            artifactFinder = mock(ArtifactFinder.class);
            helper = mock(EnforcerRuleHelper.class);
        }

        @Test
        void shouldExecuteServiceCheckingVersionMismatches() throws Exception {
            when(helper.evaluate("${project}")).thenReturn(mavenProject);
            when(helper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(helper)).thenReturn(artifactFinder);

            requireLatestDependencyVersionRule.execute(helper);

            verify(dependencyVersionCheckingService).checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifacts, log);
        }

        @Test
        void shouldConvertRuleExceptionAndRethrow() throws Exception {
            when(helper.evaluate("${project}")).thenReturn(mavenProject);
            when(helper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(helper)).thenReturn(artifactFinder);
            doThrow(new RuleException("error", List.of())).when(dependencyVersionCheckingService).checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifacts, log);

            final EnforcerRuleException e = assertThrows(EnforcerRuleException.class, () -> requireLatestDependencyVersionRule.execute(helper));

            assertThat(e.getMessage(), is("error, []"));
        }

        @Test
        void shouldConvertExceptionAndRethrow() throws Exception {
            when(helper.evaluate("${project}")).thenReturn(mavenProject);
            when(helper.getLog()).thenReturn(log);
            when(artifactFinderFactory.artifactFinderFrom(helper)).thenReturn(artifactFinder);
            doThrow(new RuntimeException("error")).when(dependencyVersionCheckingService).checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifacts, log);

            final EnforcerRuleException e = assertThrows(EnforcerRuleException.class, () -> requireLatestDependencyVersionRule.execute(helper));

            assertThat(e.getMessage(), is("error"));
        }
    }

    @Test
    void hasDefaultConstructorForMavenToInitialiseRule() {
        final RequireLatestDependencyVersionRule rule = new RequireLatestDependencyVersionRule();
        assertNotNull(rule);
    }

    @Test
    void isCacheable() {
        assertThat(requireLatestDependencyVersionRule.isCacheable(), is(false));
    }

    @Test
    void isResultValid() {
        assertThat(requireLatestDependencyVersionRule.isResultValid(null), is(false));
    }

    @Test
    void getCacheId() {
        assertThat(requireLatestDependencyVersionRule.getCacheId(), is(""));
    }
}