package uk.gov.justice.maven.rules.service;

import java.util.List;

import org.apache.maven.artifact.metadata.ArtifactMetadataSource;
import org.apache.maven.artifact.repository.ArtifactRepository;
import org.apache.maven.artifact.resolver.ArtifactResolver;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluationException;
import org.codehaus.plexus.component.repository.exception.ComponentLookupException;

public class ArtifactFinderFactory {

    public ArtifactFinder artifactFinderFrom(final EnforcerRuleHelper enforcerRuleHelper) throws ExpressionEvaluationException, ComponentLookupException {
        final ArtifactRepository localRepository = (ArtifactRepository) enforcerRuleHelper.evaluate("${localRepository}");
        @SuppressWarnings("unchecked")
        final List<ArtifactRepository> remoteRepositories = (List<ArtifactRepository>) enforcerRuleHelper.evaluate("${project.remoteArtifactRepositories}");
        final ArtifactResolver artifactResolver = (ArtifactResolver) enforcerRuleHelper.getComponent(ArtifactResolver.class);
        final ArtifactMetadataSource artifactMetadataSource = (ArtifactMetadataSource) enforcerRuleHelper.getComponent(ArtifactMetadataSource.class);

        return new MavenArtifactFinder(artifactResolver, artifactMetadataSource, localRepository, remoteRepositories);
    }
}
