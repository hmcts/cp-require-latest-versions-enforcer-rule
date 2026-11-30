package uk.gov.justice.maven.rules;

import org.apache.maven.enforcer.rule.api.EnforcerRuleException;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluationException;
import org.codehaus.plexus.component.repository.exception.ComponentLookupException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.justice.maven.rules.service.*;
import uk.gov.justice.maven.rules.service.Error;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RequireLatestMojInterfaceRuleTest {

    private static final String FILTER = "someFilter";
    private static final String PROJECT_EXPRESSION = "${project}";

    @Mock
    private PluginDependencyVersionCheckingService pluginDependencyVersionCheckingService;

    @Mock
    private EnforcerRuleHelper enforcerRuleHelper;

    @Mock
    private ArtifactFinderFactory artifactFinderFactory;

    @Mock
    private ArtifactFinder artifactFinder;

    @Mock
    private ArtifactComparatorFactory artifactComparatorFactory;

    @Mock
    private ArtifactComparator artifactComparator;

    @Mock
    private Log log;

    @InjectMocks
    private RequireLatestMojInterfaceRule requireLatestMojInterfaceRule;

    @Test
    public void shouldExecuteServiceCheckingVersionMismatches() throws Exception {

        final MavenProject mavenProject = new MavenProject();
        givenTheRuleCanBeSetUpFor(mavenProject);

        requireLatestMojInterfaceRule.setFilter(FILTER);
        requireLatestMojInterfaceRule.execute(enforcerRuleHelper);

        verify(pluginDependencyVersionCheckingService).checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);
    }

    @Test
    public void shouldFailTheRuleWithTheMessageAndErrorsIfAnInterfaceIsNotTheLatestVersion() throws Exception {

        final MavenProject mavenProject = new MavenProject();
        givenTheRuleCanBeSetUpFor(mavenProject);

        final Dependency dependency = new Dependency();
        dependency.setArtifactId("usersgroups-query-api");
        final List<Error> errors = List.of(new Error(dependency, "17.104.51"));
        final RuleException ruleException = new RuleException("Rule has failed as found higher released versions of dependencies:\n", errors);
        doThrow(ruleException).when(pluginDependencyVersionCheckingService).checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        requireLatestMojInterfaceRule.setFilter(FILTER);
        final EnforcerRuleException enforcerRuleException = assertThrows(EnforcerRuleException.class, () -> requireLatestMojInterfaceRule.execute(enforcerRuleHelper));

        assertThat(enforcerRuleException.getMessage(), is("Rule has failed as found higher released versions of dependencies:\n" + errors));
    }

    @Test
    public void shouldFailTheRuleIfTheProjectCannotBeEvaluated() throws Exception {

        when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenThrow(new ExpressionEvaluationException("Cannot evaluate ${project}"));

        final EnforcerRuleException enforcerRuleException = assertThrows(EnforcerRuleException.class, () -> requireLatestMojInterfaceRule.execute(enforcerRuleHelper));

        assertThat(enforcerRuleException.getMessage(), is("Cannot evaluate ${project}"));
    }

    @Test
    public void shouldFailTheRuleIfTheArtifactResolverCannotBeFound() throws Exception {

        when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenReturn(new MavenProject());
        when(enforcerRuleHelper.getLog()).thenReturn(log);
        when(artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper)).thenThrow(new ComponentLookupException("No ArtifactResolver", "ArtifactResolver", "default"));

        final EnforcerRuleException enforcerRuleException = assertThrows(EnforcerRuleException.class, () -> requireLatestMojInterfaceRule.execute(enforcerRuleHelper));

        assertThat(enforcerRuleException.getMessage(), containsString("No ArtifactResolver"));
    }

    @Test
    public void shouldNotBeCacheable() {
        assertThat(requireLatestMojInterfaceRule.isCacheable(), is(false));
    }

    @Test
    public void shouldNeverTreatAPreviousResultAsValid() {
        assertThat(requireLatestMojInterfaceRule.isResultValid(requireLatestMojInterfaceRule), is(false));
    }

    @Test
    public void shouldHaveAnEmptyCacheId() {
        assertThat(requireLatestMojInterfaceRule.getCacheId(), is(""));
    }

    private void givenTheRuleCanBeSetUpFor(final MavenProject mavenProject) throws Exception {
        when(enforcerRuleHelper.evaluate(PROJECT_EXPRESSION)).thenReturn(mavenProject);
        when(enforcerRuleHelper.getLog()).thenReturn(log);
        when(artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper)).thenReturn(artifactFinder);
        when(artifactComparatorFactory.artifactComparatorOf(FILTER, log)).thenReturn(artifactComparator);
    }
}
