package uk.gov.justice.maven.rules;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.justice.maven.rules.service.ArtifactComparator;
import uk.gov.justice.maven.rules.service.ArtifactComparatorFactory;
import uk.gov.justice.maven.rules.service.ArtifactFinder;
import uk.gov.justice.maven.rules.service.ArtifactFinderFactory;
import uk.gov.justice.maven.rules.service.PluginDependencyVersionCheckingService;
import uk.gov.justice.maven.rules.service.MavenArtifactFinder;

import java.util.List;

import org.apache.maven.artifact.repository.ArtifactRepository;
import org.apache.maven.artifact.resolver.ArtifactResolver;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.monitor.logging.DefaultLog;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
public class RequireLatestVersionsRuleTest {

    private static final ArtifactResolver NOT_USED_ARTIFACT_RESOLVER = null;
    private static final ArtifactRepository NOT_USED_LOCAL_REPOSITORY = null;
    private static final List<ArtifactRepository> NOT_USED_REMOTE_REPOSITORIES = null;
    private static final String NOT_USED_FILTER = null;
    private static final Log NOT_USED_LOG = null;

    @Mock
    private PluginDependencyVersionCheckingService pluginDependencyVersionCheckingService;

    @Mock
    private EnforcerRuleHelper helper;

    @Mock
    private ArtifactFinderFactory artifactFinderFactory;

    @Mock
    private ArtifactComparatorFactory artifactComparatorFactory;

    @InjectMocks
    private RequireLatestVersionsRule requireLatestVersionsRule;

    @Test
    public void shouldExecuteServiceCheckingVersionMismatches() throws Exception {

        final MavenProject mavenProject = new MavenProject();
        final String filter = "someFilter";
        final DefaultLog log = new DefaultLog(null);

        final ArtifactFinder artifactFinder = new MavenArtifactFinder(NOT_USED_ARTIFACT_RESOLVER, NOT_USED_LOCAL_REPOSITORY, NOT_USED_REMOTE_REPOSITORIES);
        final ArtifactComparator artifactComparator = new ArtifactComparator(NOT_USED_FILTER, NOT_USED_LOG);

        when(helper.evaluate("${project}")).thenReturn(mavenProject);
        when(helper.getLog()).thenReturn(log);
        when(artifactFinderFactory.artifactFinderFrom(helper)).thenReturn(artifactFinder);
        when(artifactComparatorFactory.artifactComparatorOf(filter, log)).thenReturn(artifactComparator);

        requireLatestVersionsRule.setFilter(filter);

        requireLatestVersionsRule.execute(helper);

        verify(pluginDependencyVersionCheckingService).checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);
    }
}