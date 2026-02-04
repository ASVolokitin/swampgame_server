CREATE OR REPLACE FUNCTION delete_shared_item_if_zero()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.item_count = 0 THEN
        DELETE FROM shared_items
        WHERE owner_id = NEW.owner_id
          AND friend_id = NEW.friend_id
          AND item_id = NEW.item_id;
        RETURN NULL;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER shared_items_check_zero
AFTER UPDATE OF item_count ON shared_items
FOR EACH ROW
WHEN (NEW.item_count <= 0)
EXECUTE FUNCTION delete_shared_item_if_zero();