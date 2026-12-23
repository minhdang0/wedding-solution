package com.invitation.api.sql;

public final class HomeSQLCreator {
	public String getTemplateOutStanding() {
		String sql = """
				SELECT
					    t.id,
					    t.code,
					    t.name,
					    t.tagline,
					    t.thumbnail_url AS poster,
					    t.base_price AS price,
					    t.tags,
					    t.colors,
					    t.features,
					    t.badge,
					    t.view_count AS views,
					    tv.public_base_url,
					    tv.entry_file,
					    tv.manifest -> 'preview' AS preview
					FROM templates t
					JOIN template_versions tv
					    ON tv.id = t.current_version_id
					   AND tv.template_id = t.id
					WHERE t.deleted_flag = FALSE
					  AND t.status = 'ACTIVE'
					  AND tv.deleted_flag = FALSE
					  AND tv.status = 'READY'
					ORDER BY t.view_count DESC, t.id DESC
					LIMIT 6;
				""";
		return sql;
				
	}
}
